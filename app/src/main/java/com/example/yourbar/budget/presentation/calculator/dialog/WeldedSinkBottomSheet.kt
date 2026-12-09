
package com.example.yourbar.budget.presentation.calculator.dialog

import com.example.yourbar.budget.domain.calculator.models.SolidSinkType

internal class WeldedSinkBottomSheet(
    private val currentWidth: Int,
    private val currentDepth: Int,
    private val solidSinkType: SolidSinkType,
    private val isCustomIceBath: Boolean,
    private val customIceBathWidthMm: Int,
    private val onApply: (Int, Int, Int) -> Unit,
    private val onReset: () -> Unit
) {


    fun show(host: BudgetModalHost, showMessage: (String) -> Unit) {
        val fields = DimensionFields()


        // Ширина ванны для льда, занимаемая на столешнице.
        // Если ванна стандартная, она уже занимает всю доступную
        // ширину с учётом существующих правил расчёта.
        val iceBathWidth = if (
            isCustomIceBath && customIceBathWidthMm > 0
        ) {
            customIceBathWidthMm
        } else {
            if (solidSinkType != SolidSinkType.NONE) {
                currentWidth - solidSinkType.widthMm - 150
            } else {
                currentWidth - 100
            }
        }

        // Свободная ширина для дополнительной сварной мойки.
        val maxWidth = if (
            !isCustomIceBath || customIceBathWidthMm <= 0
        ) {
            // Стандартная ванна занимает доступное пространство.
            0
        } else {
            if (solidSinkType != SolidSinkType.NONE) {
                currentWidth -
                        solidSinkType.widthMm -
                        iceBathWidth -
                        150
            } else {
                currentWidth -
                        iceBathWidth -
                        100
            }
        }

        // Глубина сварной мойки всегда ограничена глубиной станции −100 мм.
        val maxDepth = currentDepth - 100

        val info =
            "Макс. ширина: ${maxWidth.coerceAtLeast(0)} мм\n" +
                    "Макс. глубина: ${maxDepth.coerceAtLeast(0)} мм"

        host.show {
            DimensionsAlert("Размеры сварной мойки", info, fields, host::dismiss, onReset = { host.dismiss(); onReset() }, onApply = apply@ {
                host.dismiss()
                val w = fields.width
                    .trim().toIntOrNull()
                val d = fields.depth
                    .trim().toIntOrNull()
                val h = fields.height
                    .trim().toIntOrNull()

                if (w == null || d == null || h == null ||
                    w <= 0 || d <= 0 || h <= 0
                ) {
                    showMessage("Заполните все поля")
                    return@apply
                }

                if (maxWidth <= 0 || w > maxWidth) {
                    showMessage("Ширина не более ${maxWidth.coerceAtLeast(0)} мм")
                    return@apply
                }

                if (maxDepth <= 0 || d > maxDepth) {
                    showMessage("Глубина не более ${maxDepth.coerceAtLeast(0)} мм")
                    return@apply
                }

                onApply(w, d, h)
            })
        }
    }
}
