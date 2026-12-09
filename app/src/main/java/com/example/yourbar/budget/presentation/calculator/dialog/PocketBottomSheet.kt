package com.example.yourbar.budget.presentation.calculator.dialog

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha

internal class PocketBottomSheet(private val currentCount: Int, private val currentHeightChoice: Int, private val onApply: (Int, Int) -> Unit) {
    fun show(host: BudgetModalHost) {
        var count by mutableStateOf(currentCount.takeIf { it in 1..2 } ?: 0)
        var height by mutableStateOf(if (currentHeightChoice == 0) 0 else 1)
        host.sheet {
            SheetContent(footer = {
                BudgetDialogActions(onApply = { onApply(count, height); host.dismiss() }, filledApply = true)
            }) {
                DialogLabel("Карман для бутылок", 22, true)
                DialogGap(20)
                DialogLabel("Стандартная глубина кармана 110мм, высота передней полки 100мм(развёртка 120мм),к высоте кармана в развёртке прибавлено 10мм", 14, secondary = true)
                DialogGap(18)
                DialogLabel("Количество карманов:", 16, true)
                DialogGap(8)
                DialogChoices(listOf(0 to "0 шт", 1 to "1 шт", 2 to "2 шт"), count, { count = it }, horizontal = true, weighted = true)
                DialogGap(20)
                Box(Modifier.alpha(if (count > 0) 1f else 0.4f)) { DialogLabel("Высота кармана:", 16, true) }
                DialogGap(8)
                Box(Modifier.alpha(if (count > 0) 1f else 0.4f)) {
                    DialogChoices(listOf(0 to "250 мм", 1 to "200 мм"), height, { height = it }, horizontal = true, weighted = true, enabled = count > 0)
                }
                DialogGap(24)
            }
        }
    }
}
