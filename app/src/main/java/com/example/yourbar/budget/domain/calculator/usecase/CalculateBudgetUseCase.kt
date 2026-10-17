package com.example.yourbar.budget.domain.calculator.usecase

import com.example.yourbar.budget.domain.calculator.models.CalculationInputParams
import com.example.yourbar.budget.domain.calculator.models.CalculationResult
import com.example.yourbar.budget.domain.calculator.models.SolidSinkType
import com.example.yourbar.budget.domain.calculator.models.SteelType

class CalculateBudgetUseCase {

    companion object {
        private const val DENSITY_AISI_304 = 7900.0
        private const val DENSITY_AISI_430 = 7700.0

        private const val POCKET_FRONT_H = 120
        private const val POCKET_DEPTH = 110
        private const val POCKET_THICK = 1.5

        private const val AUTO_ADD_MM = 90
        private const val SINK_FIXED_H = 250
        private const val SINK_REDUCE_D = 70
        private const val WALL_EXTRA_H = 30
        private const val WALL_EXTRA_D = 30
        private const val WALL_EXTRA_FB_H = 15
        private const val PART_ADD_H = 5
        private const val PART_REDUCE_D = 32
        private const val PART_REDUCE_W = 220

        private const val SHELF_DEPTH = 230
        private const val SHELF_HEIGHT = 310
        private const val SHELF_THICK = 1.5
        private const val LEG_WEIGHT_KG = 0.04
    }

    fun execute(params: CalculationInputParams): CalculationResult {
        val adjustableLegCount = params.adjustableLegCount
        val faucetHoleCount = params.faucetHoleCount
        val backBoardCount = params.backBoardCount

        // 1. Габариты столешницы
        val countertopWidthMm = params.widthMm + AUTO_ADD_MM
        val countertopDepthMm = params.depthMm + AUTO_ADD_MM

        val densityMain = when (params.steelType) {
            SteelType.AISI_304 -> DENSITY_AISI_304
            SteelType.AISI_430 -> DENSITY_AISI_430
        }

        val totalAreaM2 = (countertopWidthMm * countertopDepthMm) / 1_000_000.0
        val thicknessM = params.thicknessMm / 1000.0
        val weightMain = totalAreaM2 * thicknessM * densityMain

        // 2. Карманы
        val pocketBackH = params.pocketHeightMm

        val pocketWidthMm = if (params.isShelfAdded) {
            maxOf(params.widthMm - params.blenderShelfWidthMm, 0)
        } else {
            params.widthMm
        }

        val (weightPerPocket, totalPocketsWeightKg, additionalPocketsTotalWeightKg) = if (params.pocketCount > 0) {
            val areaFront = (pocketWidthMm / 1000.0) * (POCKET_FRONT_H / 1000.0)
            val areaBack = (pocketWidthMm / 1000.0) * (pocketBackH / 1000.0)
            val areaBottom = (pocketWidthMm / 1000.0) * (POCKET_DEPTH / 1000.0)
            val sideH = pocketBackH - 10
            val areaSides = 2 * ((sideH / 1000.0) * (POCKET_DEPTH / 1000.0))

            val totalAreaPerPocket = areaFront + areaBack + areaBottom + areaSides
            val volPerPocket = totalAreaPerPocket * (POCKET_THICK / 1000.0)
            val wp = volPerPocket * DENSITY_AISI_430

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
            sinkD = params.depthMm - SINK_REDUCE_D
            sinkH = SINK_FIXED_H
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
            userH = SINK_FIXED_H
        }

// Перед + зад (2 шт): (userW + 30) × (userH + 15)
        val fbArea = 2 * ((userW + 30) / 1000.0) * ((userH + 15) / 1000.0)
// Дно: (userW + 30) × userD
        val bArea = ((userW + 30) / 1000.0) * (userD / 1000.0)
// Боковые (2 шт): (userD + 30) × (userH + 30)
        val sArea = 2 * ((userD + 30) / 1000.0) * ((userH + 30) / 1000.0)

        val volSink = (fbArea + bArea + sArea) * (1.0 / 1000.0)
        val weightSink = volSink * DENSITY_AISI_304



        // 4. Вставка дренажная (Перфорированная вставка)
// Используем userW / userD из секции 3 — те же, что для веса ванны
        val insW = userW + 25
        val insD = userD + 20

        val volInsert = (insW / 1000.0) * (insD / 1000.0) * (0.8 / 1000.0)
        val weightInsert = volInsert * DENSITY_AISI_430


        // 5. Перегородки
        val part12H = (sinkH + PART_ADD_H) / 1000.0
        val part12D = (sinkD - PART_REDUCE_D) / 1000.0
        val volPart12 = (part12H * part12D) * (0.8 / 1000.0)
        val weightPart12 = 2 * volPart12 * DENSITY_AISI_430

// userW уже вычислен в секции 3 — одинаковый для кастомной и дефолтной
        val part3W = userW - 220

        if (part3W <= 0) throw IllegalArgumentException("Ширина мойки слишком мала для 3-й перегородки")

        val part3H = (sinkH + PART_ADD_H) / 1000.0
        val volPart3 = (part3H * (part3W / 1000.0)) * (0.8 / 1000.0)
        val weightPart3 = volPart3 * DENSITY_AISI_430

        val weightPartitions = weightPart12 + weightPart3



        // 6. Полка для блендера
        val shelfWidthMm = params.blenderShelfWidthMm
        val blenderShelfWeight = if (params.isShelfAdded && shelfWidthMm > 0) {
            val shelfSideH = SHELF_HEIGHT - 10
            val shelfSideD = SHELF_DEPTH - 10
            val sideTrianglesArea = 2.0 * ((shelfSideH * shelfSideD) / 2.0)

            val shelfAreaM2 = (shelfWidthMm * SHELF_DEPTH + shelfWidthMm * SHELF_HEIGHT + sideTrianglesArea) / 1_000_000.0
            shelfAreaM2 * (SHELF_THICK / 1000.0) * DENSITY_AISI_430
        } else 0.0

        // Суммирование по маркам стали
        var total304 = 0.0
        var total430 = 0.0

        when (params.steelType) {
            SteelType.AISI_304 -> total304 += weightMain
            SteelType.AISI_430 -> total430 += weightMain
        }
        total430 += totalPocketsWeightKg + weightInsert + weightPartitions + blenderShelfWeight
        total304 += weightSink

        val totalLegWeight = adjustableLegCount * LEG_WEIGHT_KG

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
            solidSinkType = params.solidSinkType
        )
    }
}
