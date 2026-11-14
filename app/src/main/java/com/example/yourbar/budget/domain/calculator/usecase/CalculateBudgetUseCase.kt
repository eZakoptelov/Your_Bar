package com.example.yourbar.budget.domain.calculator.usecase

import com.example.yourbar.budget.domain.calculator.models.CalculationInputParams
import com.example.yourbar.budget.domain.calculator.models.CalculationResult
import com.example.yourbar.budget.domain.calculator.models.SolidSinkType
import com.example.yourbar.budget.domain.calculator.models.SteelType
import com.example.yourbar.utils.Constants

class CalculateBudgetUseCase {

    fun execute(params: CalculationInputParams): CalculationResult {
        require(params.rinserCount in 0..3) { "Количество ринзеров должно быть от 0 до 3" }
        require(params.isDripTrayAdded || params.rinserCount == 0) {
            "Ринзер можно добавить только вместе с каплесборником"
        }
        if (params.isDripTrayAdded) {
            require(params.dripTrayWidthMm > 0 && params.dripTrayDepthMm > 0) {
                "Укажите ширину и глубину каплесборника"
            }
        }

        val adjustableLegCount = params.adjustableLegCount
        val faucetHoleCount = params.faucetHoleCount
        val backBoardCount = params.backBoardCount


        // 1. Габариты и вес столешницы
        val countertopWidthMm = params.widthMm + Constants.AUTO_ADD_MM
        val countertopDepthMm = params.depthMm + Constants.AUTO_ADD_MM

        val densityCountertop = when (params.steelType) {
            SteelType.AISI_304 -> Constants.DENSITY_AISI_304
            SteelType.AISI_430 -> Constants.DENSITY_AISI_430
        }

        val totalAreaM2 =
            (countertopWidthMm * countertopDepthMm) / 1_000_000.0

        val thicknessM = params.thicknessMm / 1000.0
        val weightMain = totalAreaM2 * thicknessM * densityCountertop


        // 2. Карманы
        val pocketBackH = params.pocketHeightMm

        val pocketWidthMm = if (params.isShelfAdded) {
            maxOf(params.widthMm - params.blenderShelfWidthMm, 0)
        } else {
            params.widthMm
        }

        val (weightPerPocket, totalPocketsWeightKg, additionalPocketsTotalWeightKg) = if (params.pocketCount > 0) {
            val areaFront = (pocketWidthMm / 1000.0) * (Constants.POCKET_FRONT_H / 1000.0)
            val areaBack = (pocketWidthMm / 1000.0) * (pocketBackH / 1000.0)
            val areaBottom = (pocketWidthMm / 1000.0) * (Constants.POCKET_DEPTH / 1000.0)
            val sideH = pocketBackH - 10
            val areaSides = 2 * ((sideH / 1000.0) * (Constants.POCKET_DEPTH / 1000.0))

            val totalAreaPerPocket = areaFront + areaBack + areaBottom + areaSides
            val volPerPocket = totalAreaPerPocket * (Constants.POCKET_THICK / 1000.0)
            val wp = volPerPocket * Constants.DENSITY_AISI_430

            val total = wp * params.pocketCount
            val additional = if (params.pocketCount > 1) wp * (params.pocketCount - 1) else 0.0
            Triple(wp, total, additional)
        } else {
            Triple(0.0, 0.0, 0.0)
        }

        // 3. Мойка (Ванна для льда)
        val solidSink = params.solidSinkType

        val sinkW: Int
        val sinkD: Int
        val sinkH: Int

        if (params.isCustomIceBath && params.customIceBathWidthMm > 0) {
            sinkW = params.customIceBathWidthMm
            sinkD = params.customIceBathDepthMm
            sinkH = params.customIceBathHeightMm
        } else {
            sinkW = if (solidSink != SolidSinkType.NONE) {
                if (params.isAdmin) params.widthMm - solidSink.widthMm - 120  // было -60
                else params.widthMm - solidSink.widthMm - 150
            } else {
                if (params.isAdmin) params.widthMm - 70
                else params.widthMm - 100
            }
            sinkD = params.depthMm - Constants.SINK_REDUCE_D
            sinkH = Constants.SINK_FIXED_H
        }

        if (sinkW <= 0 || sinkD <= 0) throw IllegalArgumentException("Размеры слишком малы для мойки")

        val insulationAreaSqM = (sinkW / 1000.0) * (sinkD / 1000.0)

// ── Вес ванны: единая формула от введённых пользователем размеров ──
        val userW: Int
        val userD: Int
        val userH: Int

        if (params.isCustomIceBath && params.customIceBathWidthMm > 0) {
            userW = params.customIceBathWidthMm
            userD = params.customIceBathDepthMm
            userH = params.customIceBathHeightMm
        } else {
            userW = if (solidSink != SolidSinkType.NONE) {
                params.widthMm - solidSink.widthMm - 150
            } else {
                params.widthMm - 100
            }
            userD = params.depthMm - 100
            userH = Constants.SINK_FIXED_H
        }

// Перед + зад (2 шт): (userW + 30) × (userH + 15)
        val fbArea = 2 * ((userW + 30) / 1000.0) * ((userH + 15) / 1000.0)
// Дно: (userW + 30) × userD
        val bArea = ((userW + 30) / 1000.0) * (userD / 1000.0)
// Боковые (2 шт): (userD + 30) × (userH + 30)
        val sArea = 2 * ((userD + 30) / 1000.0) * ((userH + 30) / 1000.0)

        val volSink = (fbArea + bArea + sArea) * (1.0 / 1000.0)
        val weightSink = volSink * Constants.DENSITY_AISI_304

// 3.1. Сварная мойка — отдельный расчёт, всегда AISI 304
        val weldedSinkWeightKg = if (
            params.isWeldedSinkAdded &&
            params.weldedSinkWidthMm > 0 &&
            params.weldedSinkDepthMm > 0 &&
            params.weldedSinkHeightMm > 0
        ) {
            val weldedW = params.weldedSinkWidthMm
            val weldedD = params.weldedSinkDepthMm
            val weldedH = params.weldedSinkHeightMm

            // Передняя и задняя стенки
            val weldedFbArea =
                2 * ((weldedW + 30) / 1000.0) *
                        ((weldedH + 15) / 1000.0)

            // Дно
            val weldedBottomArea =
                ((weldedW + 30) / 1000.0) *
                        (weldedD / 1000.0)

            // Две боковые стенки
            val weldedSideArea =
                2 * ((weldedD + 30) / 1000.0) *
                        ((weldedH + 30) / 1000.0)

            val weldedVolume =
                (weldedFbArea + weldedBottomArea + weldedSideArea) *
                        (1.0 / 1000.0)

            weldedVolume *Constants.DENSITY_AISI_304
        } else {
            0.0
        }

        // 4. Вставка дренажная (Перфорированная вставка)
// Используем userW / userD из секции 3 — те же, что для веса ванны
        val insW = userW + 25
        val insD = userD + 20

        val volInsert = (insW / 1000.0) * (insD / 1000.0) * (0.8 / 1000.0)
        val weightInsert = volInsert * Constants.DENSITY_AISI_430


        // 5. Перегородки
        val part12H = (sinkH + Constants.PART_ADD_H) / 1000.0
        val part12D = (sinkD - Constants.PART_REDUCE_D) / 1000.0
        val volPart12 = (part12H * part12D) * (0.8 / 1000.0)
        val weightPart12 = 2 * volPart12 * Constants.DENSITY_AISI_430

// userW уже вычислен в секции 3 — одинаковый для кастомной и дефолтной
        val part3W = userW - 220

        if (part3W <= 0) throw IllegalArgumentException("Ширина мойки слишком мала для 3-й перегородки")

        val part3H = (sinkH + Constants.PART_ADD_H) / 1000.0
        val volPart3 = (part3H * (part3W / 1000.0)) * (0.8 / 1000.0)
        val weightPart3 = volPart3 * Constants.DENSITY_AISI_430

        val weightPartitions = weightPart12 + weightPart3



        // 6. Полка для блендера
        val shelfWidthMm = params.blenderShelfWidthMm
        val blenderShelfWeight = if (params.isShelfAdded && shelfWidthMm > 0) {
            val shelfSideH = Constants.SHELF_HEIGHT - 10
            val shelfSideD = Constants.SHELF_DEPTH - 10
            val sideTrianglesArea = 2.0 * ((shelfSideH * shelfSideD) / 2.0)

            val shelfAreaM2 = (shelfWidthMm * Constants.SHELF_DEPTH + shelfWidthMm * Constants.SHELF_HEIGHT + sideTrianglesArea) / 1_000_000.0
            shelfAreaM2 * (Constants.SHELF_THICK / 1000.0) * Constants.DENSITY_AISI_430
        } else 0.0

        // 7. Каплесборник: ванночка + вставная перфорированная поверхность.
        // Обе детали AISI 430, толщина 1 мм.
        // Пользователь вводит габариты готового каплесборника (W × D).
        // Для каждой заготовки добавляется по 30 мм на загиб с каждой стороны:
        // +60 мм к ширине и +60 мм к глубине. Высота каждого загиба — 30 мм.
        val dripTrayBodyWeightKg: Double
        val dripTraySurfaceWeightKg: Double

        if (params.isDripTrayAdded) {
            val blankWidthM = (params.dripTrayWidthMm + 60) / 1000.0
            val blankDepthM = (params.dripTrayDepthMm + 60) / 1000.0
            val dripTrayThicknessM = 1.0 / 1000.0

            // Площадь заготовки ванночки: габариты готового дна + загибы 30 мм
            // по двум противоположным сторонам каждого измерения.
            val bodyBlankAreaM2 = blankWidthM * blankDepthM
            dripTrayBodyWeightKg =
                bodyBlankAreaM2 * dripTrayThicknessM * Constants.DENSITY_AISI_430

            // Перфорированная вставка рассчитывается по своей заготовке того же
            // размера (+60 мм: по 30 мм загиба с каждой стороны).
            // Масса отверстий не вычитается, поскольку параметры перфорации
            // (диаметр и шаг) в заказе пока не задаются.
            val surfaceBlankAreaM2 = blankWidthM * blankDepthM
            dripTraySurfaceWeightKg =
                surfaceBlankAreaM2 * dripTrayThicknessM * Constants.DENSITY_AISI_430
        } else {
            dripTrayBodyWeightKg = 0.0
            dripTraySurfaceWeightKg = 0.0
        }

        // Суммирование по маркам стали
        var total304 = 0.0
        var total430 = 0.0

        when (params.steelType) {
            SteelType.AISI_304 -> total304 += weightMain
            SteelType.AISI_430 -> total430 += weightMain
        }
        total430 += totalPocketsWeightKg + weightInsert + weightPartitions + blenderShelfWeight +
                dripTrayBodyWeightKg + dripTraySurfaceWeightKg
        total304 += weightSink + weldedSinkWeightKg

        val totalLegWeight = adjustableLegCount * Constants.LEG_WEIGHT_KG

        return CalculationResult(
            totalWeightKg = total304 + total430 + totalLegWeight,
            countertopWeightKg = weightMain,
            pocketWeightKg = if (params.pocketCount > 0) weightPerPocket else 0.0,
            additionalPocketsTotalWeightKg = additionalPocketsTotalWeightKg,
            sinkWeightKg = weightSink,
            insertWeightKg = weightInsert,
            partitionsWeightKg = weightPartitions,
            weightAisi304Kg = total304,
            weightAisi430Kg = total430,
            blenderShelfWeightKg = blenderShelfWeight,
            insulationAreaSqM = insulationAreaSqM,
            faucetHoleCount = faucetHoleCount,
            backBoardCount = backBoardCount,
            adjustableLegCount = adjustableLegCount,
            pocketHeightMm = params.pocketHeightMm,
            solidSinkType = params.solidSinkType,
            iceBathWidthMm = userW,
            iceBathDepthMm = userD,
            iceBathHeightMm = userH,
            weldedSinkWeightKg = weldedSinkWeightKg,
            weldedSinkWidthMm = params.weldedSinkWidthMm,
            weldedSinkDepthMm = params.weldedSinkDepthMm,
            weldedSinkHeightMm = params.weldedSinkHeightMm,
            dripTrayBodyWeightKg = dripTrayBodyWeightKg,
            dripTraySurfaceWeightKg = dripTraySurfaceWeightKg

        )
    }
}
