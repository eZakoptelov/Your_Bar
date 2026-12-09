package com.example.yourbar.budget.presentation.calculator.dialog

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.example.yourbar.R
import com.example.yourbar.core.compose.OriginalText
import com.example.yourbar.budget.domain.calculator.models.SolidSinkType

internal class SinkBottomSheet(private val currentType: SolidSinkType, private val stationWidthMm: Int, private val stationDepthMm: Int, private val onApply: (SolidSinkType) -> Unit) {
    fun show(host: BudgetModalHost) {
        var selected by mutableStateOf(currentType)
        host.sheet {
            SheetContent(footer = {
                BudgetDialogActions(onApply = { if (solidSinkWarning(selected, stationWidthMm, stationDepthMm) == null) { onApply(selected); host.dismiss() } }, applyEnabled = solidSinkWarning(selected, stationWidthMm, stationDepthMm) == null, filledApply = true)
            }) {
                DialogLabel("Цельнотянутая мойка", 22, true)
                DialogGap(8)
                DialogLabel("Высота всех моек — 250 мм", 14, secondary = true)
                DialogGap(20)
                DialogLabel("Размер мойки (ширина × глубина):", 16, true)
                DialogGap(8)
                DialogChoices(listOf(SolidSinkType.NONE to "Без цельнотянутой мойки", SolidSinkType.SINK_400x400 to "400×400 мм", SolidSinkType.SINK_400x500 to "400×500 мм", SolidSinkType.SINK_500x500 to "500×500 мм", SolidSinkType.SINK_500x400 to "500×400 мм"), selected, { selected = it }, bottomPadding = 8)
                DialogGap(8)
                val warning = solidSinkWarning(selected, stationWidthMm, stationDepthMm)
                if (warning != null) {
                    OriginalText(warning, 14, colorId = R.color.input_value)
                    DialogGap(16)
                }
            }
        }
    }
}
