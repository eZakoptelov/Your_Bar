package com.example.yourbar.cart.presentation.compose

import com.example.yourbar.budget.domain.calculator.models.DripTraySpec
import com.example.yourbar.cart.domain.CartItem

/** Original CartAdapter presentation text, independent of Android Views. */
internal fun CartItem.cardDetails(isAdmin: Boolean): String {
    if (!isAdmin) return briefCardDetails()
    val item = this
    val plywoodAreaSqM = (item.widthMm * item.depthMm) / 1_000_000.0

    return buildString {
        append("Сталь: ${item.steelType}")
        append("  |  Толщина: ${item.thicknessMm} мм")
        append("  |  Карманов: ${item.pocketsCount}")
        append("\nТруба 25×25: ${"%.1f".format(item.pipeMeters)} мп")
        append("\nФанера: ${"%.2f".format(plywoodAreaSqM)} м²")
        if (item.faucetHoleCount > 0) append("\nОтверстий для смесителя: ${item.faucetHoleCount} шт")
        if (item.backBoardCount > 0) append("\nЗадний борт: ${item.backBoardCount} шт")
        if (item.adjustableLegCount > 0) append("\nРегулируемые опоры: ${item.adjustableLegCount} шт")
        val trays = item.dripTrays.ifEmpty {
            if (item.isDripTrayAdded && item.dripTrayWidthMm > 0 && item.dripTrayDepthMm > 0) {
                listOf(
                    DripTraySpec(
                        widthMm = item.dripTrayWidthMm,
                        depthMm = item.dripTrayDepthMm,
                        rinserCount = item.rinserCount
                    )
                )
            } else emptyList()
        }
        trays.forEachIndexed { index, tray ->
            append("\nКаплесборник №${index + 1}: ${tray.widthMm}×${tray.depthMm} мм")
            if (tray.rinserCount > 0) {
                append("; ринзеров: ${tray.rinserCount} шт. Ø120 мм")
            }
        }
        if (item.solidSinkType != "NONE") {
            val sinkLabel = when (item.solidSinkType) {
                "SINK_400x400" -> "400×400"
                "SINK_400x500" -> "400×500"
                "SINK_500x500" -> "500×500"
                "SINK_500x400" -> "500×400"
                else -> item.solidSinkType
            }
            append("\nЦельнотянутая мойка: $sinkLabel мм")
            if (item.isWeldedSinkAdded) {
                append(
                    "\nСварная мойка: " +
                            "${item.weldedSinkWidthMm}×" +
                            "${item.weldedSinkDepthMm}×" +
                            "${item.weldedSinkHeightMm} мм"
                )
            }
        }
    }
}

private fun CartItem.briefCardDetails(): String {
    val item = this
    return buildString {
        append("Размер: ${item.widthMm}×${item.depthMm}×${item.heightMm} мм")
        append("\nСталь: ${item.steelType}")
        append("\nТолщина металла: ${item.thicknessMm} мм")
    }
}
