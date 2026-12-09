package com.example.yourbar.budget.domain.calculator.models

import com.example.yourbar.utils.Constants
import com.example.yourbar.budget.domain.calculator.SinkWeightCalculator

object StationPartsBuilder {

    fun build(
        params: CalculationInputParams,
        result: CalculationResult,
        isAdmin: Boolean = true,
        pipeMeters: Double = 0.0
    ): List<StationPart> {
        val parts = mutableListOf<StationPart>()
        val steel = params.steelType.displayName


        // ── 1. Столешница ──
        val countertopW = params.widthMm + Constants.AUTO_ADD_MM
        val countertopD = params.depthMm + Constants.AUTO_ADD_MM

        val countertopSteel = params.steelType.displayName
        val countertopThickness = params.thicknessMm

        parts.add(
            StationPart(
                title = "Столешница",
                dimensions = if (isAdmin) {
                    "${countertopW}×${countertopD} мм"
                } else {
                    "${countertopW}×${countertopD} мм\n" +
                            "Толщина стали: ${countertopThickness.toString().removeSuffix(".0")} мм"
                },
                steelType = countertopSteel,
                thicknessMm = countertopThickness,
                weightKg = result.countertopWeightKg,
                quantity = 1
            )
        )


        // ── 2. Карман для бутылок ──
        if (params.pocketCount > 0) {
            val pocketWidthMm = if (params.isShelfAdded) {
                maxOf(params.widthMm - params.blenderShelfWidthMm, 0)
            } else {
                params.widthMm
            }

            val pocketWeight = (result.pocketWeightKg + result.additionalPocketsTotalWeightKg) / params.pocketCount

            parts.add(
                StationPart(
                    title = "Карман для бутылок",
                    dimensions = if (isAdmin) {
                        "${pocketWidthMm}×${Constants.POCKET_FRONT_H}×${Constants.POCKET_DEPTH} мм\n" +
                                "Задняя стенка ${params.pocketHeightMm} мм\n" +
                                "Боковые стенки: 2 шт × ${params.pocketHeightMm - 10}×${Constants.POCKET_DEPTH} мм"
                    } else {
                        "${pocketWidthMm} мм"
                    },
                    steelType = "AISI 430",
                    thicknessMm = Constants.POCKET_THICK,
                    weightKg = pocketWeight,
                    quantity = params.pocketCount
                )
            )
        }

        // ── 3. Ванна для льда ──
        val sinkW: Int
        val sinkD: Int
        val sinkH: Int   // для расчётов перегородок
        val displayH: Int // для отображения

        if (params.isCustomIceBath && params.customIceBathWidthMm > 0) {
            sinkW = params.customIceBathWidthMm
            sinkD = params.customIceBathDepthMm
            sinkH = params.customIceBathHeightMm
            displayH = if (isAdmin) params.customIceBathHeightMm + 15 else params.customIceBathHeightMm
        } else {
            sinkW = if (params.solidSinkType != SolidSinkType.NONE) {
                if (isAdmin) params.widthMm - params.solidSinkType.widthMm - 120  // было -60
                else params.widthMm - params.solidSinkType.widthMm - 120
            } else {
                if (isAdmin) params.widthMm - 70
                else params.widthMm - Constants.SINK_REDUCE_W
            }
            sinkD = params.depthMm - Constants.SINK_REDUCE_D
            sinkH = Constants.SINK_FIXED_H
            displayH = if (isAdmin) Constants.SINK_FIXED_H + 15 else Constants.SINK_FIXED_H
        }

        parts.add(
            StationPart(
                title = "Ванна для льда",

                dimensions = if (isAdmin) {
                    val weightW: Int
                    val weightD: Int

                    if (params.isCustomIceBath && params.customIceBathWidthMm > 0) {
                        weightW = params.customIceBathWidthMm
                        weightD = params.customIceBathDepthMm
                    } else {
                        weightW = if (params.solidSinkType != SolidSinkType.NONE) {
                            params.widthMm - params.solidSinkType.widthMm - 150
                        } else {
                            params.widthMm - 100
                        }
                        weightD = params.depthMm - 100
                    }

                    SinkWeightCalculator.formatAdminDimensions(
                        widthMm = weightW,
                        depthMm = weightD,
                        heightMm = sinkH
                    )
                } else if (params.isCustomIceBath && params.customIceBathWidthMm > 0) {
                    "${params.customIceBathWidthMm}×${params.customIceBathDepthMm}×${params.customIceBathHeightMm} мм"
                } else {
                    val userSinkW = if (params.solidSinkType != SolidSinkType.NONE) {
                        params.widthMm - params.solidSinkType.widthMm - 150
                    } else {
                        params.widthMm - 100
                    }
                    val userSinkD = params.depthMm - 100
                    "${userSinkW}×${userSinkD}×${Constants.SINK_FIXED_H} мм"
                },

                steelType = "AISI 304",
                thicknessMm = 1.0,
                weightKg = result.sinkWeightKg,
                quantity = 1
            )
        )


        // ── 3a. Цельнотянутая мойка ──
        if (params.solidSinkType != SolidSinkType.NONE) {
            val ss = params.solidSinkType
            parts.add(
                StationPart(
                    title = "Цельнотянутая мойка",
                    dimensions = "${ss.widthMm}×${ss.depthMm}×${ss.heightMm} мм",
                    steelType = "—",
                    thicknessMm = 0.0,
                    weightKg = 0.0,
                    quantity = 1
                )
            )
        }
        // ── 3b. Сварная мойка ──
        if (params.isWeldedSinkAdded) {
            val weldedDimensions = if (isAdmin) {
                SinkWeightCalculator.formatAdminDimensions(
                    widthMm = params.weldedSinkWidthMm,
                    depthMm = params.weldedSinkDepthMm,
                    heightMm = params.weldedSinkHeightMm
                )
            } else {
                "${params.weldedSinkWidthMm}×" +
                        "${params.weldedSinkDepthMm}×" +
                        "${params.weldedSinkHeightMm} мм"
            }

            parts.add(
                StationPart(
                    title = "Сварная мойка",
                    dimensions = weldedDimensions,
                    steelType = "AISI 304",
                    thicknessMm = 1.0,
                    weightKg = result.weldedSinkWeightKg,
                    quantity = 1
                )
            )
        }

        // ── 3c. Каплесборники: отдельные ванночки и перфорированные поверхности ──
        params.dripTrays.forEachIndexed { index, tray ->
            val number = index + 1
            val trayWeight = result.dripTrayWeights.getOrNull(index)

            // Ванночка: +80 мм к ширине и глубине
            // 30 мм загиб + 10 мм технологический припуск с каждой стороны.
            val bodyBlankWidthMm = tray.widthMm + 80
            val bodyBlankDepthMm = tray.depthMm + 80

            val bodyBlankDescription =
                "Заготовка: ${bodyBlankWidthMm}×${bodyBlankDepthMm} мм\n" +
                        "Припуск с каждой стороны: 30 мм загиб + 10 мм технологический"

            // Перфорированная поверхность: +60 мм к ширине и глубине
            // 30 мм загиб с каждой стороны.
            val surfaceBlankWidthMm = tray.widthMm + 60
            val surfaceBlankDepthMm = tray.depthMm + 60

            val surfaceBlankDescription =
                "Заготовка: ${surfaceBlankWidthMm}×${surfaceBlankDepthMm} мм\n" +
                        "Припуск на загиб: 30 мм с каждой стороны"

            if (isAdmin) {
                parts.add(
                    StationPart(
                        title = "Каплесборник №$number — ванночка",
                        dimensions =
                            "Габариты готового изделия: ${tray.widthMm}×${tray.depthMm}×30 мм\n" +
                                    bodyBlankDescription,
                        steelType = "AISI 430",
                        thicknessMm = 1.0,
                        weightKg = trayWeight?.bodyWeightKg ?: 0.0,
                        quantity = 1
                    )
                )

                parts.add(
                    StationPart(
                        title = "Каплесборник №$number — перфорированная поверхность",
                        dimensions =
                            "Габариты готового изделия: ${tray.widthMm}×${tray.depthMm} мм\n" +
                                    surfaceBlankDescription,
                        steelType = "AISI 430",
                        thicknessMm = 1.0,
                        weightKg = trayWeight?.surfaceWeightKg ?: 0.0,
                        quantity = 1
                    )
                )

                if (tray.rinserCount > 0) {
                    parts.add(
                        StationPart(
                            title = "Ринзер для каплесборника №$number",
                            dimensions = "Ø115 мм",
                            steelType = "—",
                            thicknessMm = 0.0,
                            weightKg = 0.0,
                            quantity = tray.rinserCount
                        )
                    )
                }
            } else {
                val rinserDescription = if (tray.rinserCount > 0) {
                    "\nРинзер: ${tray.rinserCount} шт. (Ø115 мм)"
                } else {
                    ""
                }

                parts.add(
                    StationPart(
                        title = "Каплесборник №$number",
                        dimensions = "${tray.widthMm}×${tray.depthMm} мм$rinserDescription",
                        steelType = "—",
                        thicknessMm = 0.0,
                        weightKg = 0.0,
                        quantity = 1
                    )
                )
            }
        }

        // ── 4. Перфорированная вставка (только админ) ──
        if (isAdmin) {
            val userW: Int
            val userD: Int

            if (params.isCustomIceBath && params.customIceBathWidthMm > 0) {
                userW = params.customIceBathWidthMm - 30
                userD = params.customIceBathDepthMm - 30
            } else {
                userW = if (params.solidSinkType != SolidSinkType.NONE) {
                    params.widthMm - params.solidSinkType.widthMm - 150
                } else {
                    params.widthMm - 100
                }
                userD = params.depthMm - 100
            }

            val insW = userW + 25
            val insD = userD + 20

            parts.add(
                StationPart(
                    title = "Перфорированная вставка",
                    dimensions = "${insW}×${insD} мм",
                    steelType = "AISI 430",
                    thicknessMm = 0.8,
                    weightKg = result.insertWeightKg,
                    quantity = 1
                )
            )
        }


        // ── 5. Съёмные перегородки (только админ) ──
        if (isAdmin) {
            val part12H = sinkH + Constants.PART_ADD_H
            val part12D = sinkD - Constants.PART_REDUCE_D

            val userW: Int
            if (params.isCustomIceBath && params.customIceBathWidthMm > 0) {
                userW = params.customIceBathWidthMm - 30
            } else {
                userW = if (params.solidSinkType != SolidSinkType.NONE) {
                    params.widthMm - params.solidSinkType.widthMm - 150
                } else {
                    params.widthMm - 100
                }
            }

            val part3W = userW - 220
            val part3H = sinkH + Constants.PART_ADD_H

            val partitionsDesc = if (part3W > 0) {
                "Перегородки 1–2: ${part12H}×${part12D} мм\nПерегородка 3: ${part3H}×${part3W} мм"
            } else {
                "Перегородки 1–2: ${part12H}×${part12D} мм"
            }

            parts.add(
                StationPart(
                    title = "Съёмные перегородки",
                    dimensions = partitionsDesc,
                    steelType = "AISI 430",
                    thicknessMm = 0.8,
                    weightKg = result.partitionsWeightKg,
                    quantity = 1
                )
            )
        }



        // ── 6. Полка для блендера ──
        if (params.isShelfAdded && result.blenderShelfWeightKg > 0.0) {
            val shelfSideH = Constants.SHELF_HEIGHT - 10
            val shelfSideD = Constants.SHELF_DEPTH - 10

            parts.add(
                StationPart(
                    title = "Полка для блендера",
                    dimensions = if (isAdmin) {
                        "${params.blenderShelfWidthMm}×${Constants.SHELF_DEPTH}×${Constants.SHELF_HEIGHT} мм\n" +
                                "боковые стенки: 2 шт × ${shelfSideH}×${shelfSideD} мм (треугольник)"
                    } else {
                        "${params.blenderShelfWidthMm} мм"
                    },
                    steelType = "AISI 430",
                    thicknessMm = Constants.SHELF_THICK,
                    weightKg = result.blenderShelfWeightKg,
                    quantity = 1
                )
            )
        }

        // ── 7. Теплоизоляция (только админ) ──
        if (isAdmin && result.insulationAreaSqM > 0.0) {
            parts.add(
                StationPart(
                    title = "Теплоизоляция",
                    dimensions = "${String.format("%.2f", result.insulationAreaSqM)} м²",
                    steelType = "—",
                    thicknessMm = 0.0,
                    weightKg = 0.0,
                    quantity = 1
                )
            )
        }

        // ── 7a. Фанера (только админ) ──
        if (isAdmin) {
            val plywoodArea = (params.widthMm * params.depthMm) / 1_000_000.0

            parts.add(
                StationPart(
                    title = "Фанера",
                    dimensions = "${String.format("%.2f", plywoodArea)} м²",
                    steelType = "—",
                    thicknessMm = 0.0,
                    weightKg = 0.0,
                    quantity = 1
                )
            )
        }

        // ── 8. Отверстие для смесителя ──
        if (result.faucetHoleCount > 0) {
            parts.add(
                StationPart(
                    title = "Отверстие для смесителя",
                    dimensions = "${result.faucetHoleCount} шт",
                    steelType = "—",
                    thicknessMm = 0.0,
                    weightKg = 0.0,
                    quantity = result.faucetHoleCount
                )
            )
        }

        // ── 9. Задний борт ──
        if (result.backBoardCount > 0) {
            parts.add(
                StationPart(
                    title = "Задний борт",
                    dimensions = "${result.backBoardCount} шт",
                    steelType = "—",
                    thicknessMm = 0.0,
                    weightKg = 0.0,
                    quantity = result.backBoardCount
                )
            )
        }

        // ── 10. Регулируемые опоры (только админ) ──
        if (isAdmin && result.adjustableLegCount > 0) {
            parts.add(
                StationPart(
                    title = "Регулируемая опора",
                    dimensions = "${result.adjustableLegCount} шт",
                    steelType = "—",
                    thicknessMm = 0.0,
                    weightKg = result.adjustableLegCount * 0.04,
                    quantity = result.adjustableLegCount
                )
            )
        }
        // ── 11. Профильная труба 25×25 (только админ) ──
        if (isAdmin && pipeMeters > 0.0) {
            parts.add(
                StationPart(
                    title = "Профильная нержавеющая труба 25×25 мм",
                    dimensions = "${String.format("%.2f", pipeMeters)} м.п.",
                    steelType = "—",
                    thicknessMm = 0.0,
                    weightKg = 0.0,
                    quantity = 1
                )
            )
        }

        return parts
    }
}
