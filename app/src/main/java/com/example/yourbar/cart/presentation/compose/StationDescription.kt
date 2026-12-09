package com.example.yourbar.cart.presentation.compose

import com.example.yourbar.cart.domain.CartItem
import java.text.DecimalFormat

/** Text and visibility conditions from the original station details screen. */
internal fun stationDescription(item: CartItem): List<String> = buildList {
    fun addRow(text: String) { add(text) }
    addRow(
        "Барная станция (${item.widthMm} × " +
                "${item.depthMm} × ${item.heightMm} мм)"
    )

    addRow(
        "Столешница ${item.widthMm} × ${item.depthMm} мм, " +
                "сталь ${item.steelType}, " +
                "толщина ${DecimalFormat("0.##").format(item.thicknessMm)} мм"
    )

    if (item.pocketsCount > 0) {
        val pocketWidthMm = item.widthMm -
                if (item.isBlenderShelfAdded) item.blenderShelfWidthMm else 0

        addRow(
            "Карман для бутылок: ${item.pocketsCount} шт. — " +
                    "ширина $pocketWidthMm мм"
        )
    }

    if (item.isBlenderShelfAdded) {
        addRow(
            "Полка для блендера — ширина " +
                    "${item.blenderShelfWidthMm} мм"
        )
    }

    if (item.isCustomIceBath) {
        addRow(
            "Ванна для льда — теплоизолированная " +
                    "(${item.customIceBathWidthMm} × " +
                    "${item.customIceBathDepthMm} × " +
                    "${item.customIceBathHeightMm} мм)"
        )
    } else {
        addRow(
            "Ванна для льда — теплоизолированная " +
                    "(${item.iceBathWidthMm} × " +
                    "${item.iceBathDepthMm} × " +
                    "${item.iceBathHeightMm} мм)"
        )
    }

    val sinkType = item.solidSinkType

    if (!sinkType.isNullOrBlank() && sinkType != "NONE") {
        val sinkSize = when (sinkType) {
            "SINK_400x400" -> "400 × 400 мм"
            "SINK_400x500" -> "400 × 500 мм"
            "SINK_500x500" -> "500 × 500 мм"
            "SINK_500x400" -> "500 × 400 мм"
            else -> null
        }

        addRow(
            if (sinkSize != null) {
                "Цельнотянутая мойка — $sinkSize"
            } else {
                "Цельнотянутая мойка"
            }
        )
    }

    if (item.isWeldedSinkAdded) {
        addRow(
            "Сварная мойка — ${item.weldedSinkWidthMm} × " +
                    "${item.weldedSinkDepthMm} × " +
                    "${item.weldedSinkHeightMm} мм"
        )
    }

    val dripTrays = item.dripTrays.ifEmpty {
        if (
            item.isDripTrayAdded &&
            item.dripTrayWidthMm > 0 &&
            item.dripTrayDepthMm > 0
        ) {
            listOf(
                com.example.yourbar.budget.domain.calculator.models.DripTraySpec(
                    widthMm = item.dripTrayWidthMm,
                    depthMm = item.dripTrayDepthMm,
                    rinserCount = item.rinserCount
                )
            )
        } else {
            emptyList()
        }
    }

    dripTrays.forEachIndexed { index, tray ->
        val rinserText = if (tray.rinserCount > 0) {
            "; ринзеров: ${tray.rinserCount} шт. (Ø120 мм)"
        } else {
            ""
        }

        addRow(
            "Каплесборник №${index + 1} — " +
                    "${tray.widthMm} × ${tray.depthMm} мм$rinserText"
        )
    }

    if (item.pipeMeters > 0.0) {
        addRow("Каркас: труба из нержавеющей стали 25 × 25 мм")
    }

    if (item.backBoardCount > 0) {
        addRow("Борт — ${item.backBoardCount} шт.")
    }

    if (item.faucetHoleCount > 0) {
        addRow("Отверстие для смесителя: ${item.faucetHoleCount} шт.")
    }

}
