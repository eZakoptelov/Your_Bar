package com.example.yourbar.budget.presentation.calculator.dialog

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

internal class BlenderShelfBottomSheet(private val currentWidthMm: Int, private val onApply: (Int) -> Unit) {
    fun show(host: BudgetModalHost) {
        var width by mutableStateOf(currentWidthMm.takeIf { it in listOf(300,400,500) } ?: 0)
        host.sheet {
            SheetContent(footer = {
                BudgetDialogActions(onApply = { onApply(width); host.dismiss() }, filledApply = true)
            }) {
                DialogLabel("Полка для блендера", 22, true)
                DialogGap(8)
                DialogLabel("Высота всех полок — 300 мм (развёртка 310), глубина — 220 мм (развёртка 230)", 14, secondary = true)
                DialogGap(20)
                DialogLabel("Ширина полки:", 16, true)
                DialogGap(8)
                DialogChoices(listOf(0 to "Без полки", 500 to "500 мм", 400 to "400 мм", 300 to "300 мм"), width, { width = it }, bottomPadding = 8)
                DialogGap(16)
            }
        }
    }
}
