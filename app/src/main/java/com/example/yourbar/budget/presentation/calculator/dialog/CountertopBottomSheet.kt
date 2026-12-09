
package com.example.yourbar.budget.presentation.calculator.dialog

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.example.yourbar.budget.domain.calculator.models.SteelType

internal class CountertopBottomSheet(
    private val currentSteelType: SteelType,
    private val currentThickness: Double,
    private val currentWidthMm: Int,
    private val currentDepthMm: Int,
    private val currentHeightMm: Int,
    private val onApply: (
        steelType: SteelType,
        thicknessMm: Double,
        widthMm: Int,
        depthMm: Int,
        heightMm: Int
    ) -> Unit
) {


    fun show(host: BudgetModalHost) {
        var steel by mutableStateOf(currentSteelType)
        var thickness by mutableStateOf(currentThickness.takeIf { it in listOf(1.0, 1.5, 2.0) } ?: 1.0)
        val fields = DimensionFields(currentWidthMm.takeIf { it > 0 }?.toString().orEmpty(), currentDepthMm.takeIf { it > 0 }?.toString().orEmpty(), currentHeightMm.takeIf { it > 0 }?.toString().orEmpty())
        host.sheet {
            SheetContent(rounded = true, footer = {
                BudgetDialogActions(onApply = apply@ {
                    val w = fields.width.trim().toIntOrNull()
                    val d = fields.depth.trim().toIntOrNull()
                    val h = fields.height.trim().toIntOrNull()
                    if (w == null || w <= 0) { fields.widthError = "Введите ширину"; return@apply }
                    if (d == null || d <= 0) { fields.depthError = "Введите глубину"; return@apply }
                    if (h == null || h <= 0) { fields.heightError = "Введите высоту"; return@apply }
                    onApply(steel, thickness, w, d, h)
                    host.dismiss()
                }, onCancel = host::dismiss, filledApply = true, countertop = true)
            }) {
                DialogLabel("Параметры барной станции:", 22)
                DialogItalic("Столешницы")
                DialogGap(20)
                DialogLabel("Марка стали", 16)
                DialogChoices(listOf(SteelType.AISI_430 to "AISI 430", SteelType.AISI_304 to "AISI 304"), steel, { steel = it }, horizontal = true, primaryTint = false)
                DialogGap(16)
                DialogLabel("Толщина стали", 16)
                DialogChoices(listOf(1.0 to "1 мм", 1.5 to "1,5 мм", 2.0 to "2 мм"), thickness, { thickness = it }, horizontal = true, primaryTint = false)
                DialogGap(16)
                DialogNumber("Ширина барной станции в мм", fields.width, { fields.width = it; fields.widthError = null }, error = fields.widthError)
                DialogNumber("Глубина барной станции в мм", fields.depth, { fields.depth = it; fields.depthError = null }, error = fields.depthError)
                DialogNumber("Высота барной станции в мм", fields.height, { fields.height = it; fields.heightError = null }, error = fields.heightError)
                DialogGap(20)

            }
        }
    }
}
