package com.example.yourbar.budget.presentation.calculator.dialog

import com.example.yourbar.budget.domain.calculator.models.SolidSinkType

internal class IceBathBottomSheet(
    private val currentWidth: Int,
    private val currentDepth: Int,
    private val currentHeight: Int,
    private val solidSinkType: SolidSinkType,
    private val isAdmin: Boolean,
    private val onApply: (Int, Int, Int) -> Unit,
    private val onReset: () -> Unit
) {


    fun show(host: BudgetModalHost, showMessage: (String) -> Unit) {
        val fields = DimensionFields()

        // Максимальные размеры
        val maxWidth = if (solidSinkType != SolidSinkType.NONE) {
            currentWidth - solidSinkType.widthMm - 150
        } else {
            currentWidth - 100
        }
        val maxDepth = currentDepth - 100

        val info = if (solidSinkType != SolidSinkType.NONE) {
            "Макс. ширина: $maxWidth мм (станция − мойка − 150)\nМакс. глубина: $maxDepth мм (станция − 100)"
        } else {
            "Макс. ширина: $maxWidth мм (станция − 100)\nМакс. глубина: $maxDepth мм (станция − 100)"
        }

        host.show {
            DimensionsAlert("Размеры ванны для льда", info, fields, host::dismiss, onReset = { host.dismiss(); onReset() }, onApply = apply@ {
                host.dismiss()
                val w = fields.width.trim().toIntOrNull()
                val d = fields.depth.trim().toIntOrNull()
                val h = fields.height.trim().toIntOrNull()

                if (w == null || d == null || h == null || w <= 0 || d <= 0 || h <= 0) {
                    showMessage("Заполните все поля")
                    return@apply
                }

                if (w > maxWidth) {
                    showMessage("Ширина не более $maxWidth мм")
                    return@apply
                }

                if (d > maxDepth) {
                    showMessage("Глубина не более $maxDepth мм")
                    return@apply
                }

                onApply(w, d, h)
            })
        }
    }
}
