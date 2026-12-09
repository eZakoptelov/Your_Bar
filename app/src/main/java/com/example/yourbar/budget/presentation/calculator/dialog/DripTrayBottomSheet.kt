package com.example.yourbar.budget.presentation.calculator.dialog

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.AlertDialog
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.window.DialogProperties
import com.example.yourbar.R
import com.example.yourbar.budget.domain.calculator.models.DripTraySpec
import com.example.yourbar.budget.domain.calculator.models.SolidSinkType
import com.example.yourbar.budget.domain.calculator.usecase.CountertopPlacementValidator
import java.util.UUID

internal class DripTrayBottomSheet(
    private val stationWidth: Int,
    private val stationDepth: Int,
    private val existingTrays: List<DripTraySpec>,
    private val editingTray: DripTraySpec?,
    private val solidSinkType: SolidSinkType,
    private val isCustomIceBath: Boolean,
    private val customIceBathWidthMm: Int,
    private val customIceBathDepthMm: Int,
    private val isWeldedSinkAdded: Boolean,
    private val weldedSinkWidthMm: Int,
    private val weldedSinkDepthMm: Int,
    val fields: DripTrayFields = DripTrayFields(
        editingTray?.widthMm?.toString().orEmpty(), editingTray?.depthMm?.toString().orEmpty(),
        (editingTray?.rinserCount ?: 0) > 0, ((editingTray?.rinserCount ?: 0) - 1).coerceIn(0, 2))
) {
    val editingId get() = editingTray?.id

    fun show(host: BudgetModalHost, showMessage: (String) -> Unit, onResult: (List<DripTraySpec>) -> Unit,
        onDismiss: () -> Unit) {
        val usableWidth = (stationWidth - 100).coerceAtLeast(0)
        val usableDepth = (stationDepth - 100).coerceAtLeast(0)
        val info = "Полезная область станции: ${usableWidth}×${usableDepth} мм. " +
            "Между изделиями и от краёв — 50 мм. Разрешён поворот на 90°."
        val editingId = this.editingId
        var deleting by mutableStateOf(false)
        fun close() { host.dismiss(); onDismiss() }
        val applyChanges: () -> Unit = apply@ {
            val width = fields.width.trim().toIntOrNull()

            val depth = fields.depth.trim().toIntOrNull()

            if (
                width == null ||
                depth == null ||
                width <= 0 ||
                depth <= 0
            ) {
                showMessage(
                    "Укажите корректные ширину и глубину"
                )
                return@apply
            }

            val rinserCount = if (
                fields.addRinser
            ) {
                fields.count + 1
            } else {
                0
            }

            // Проверка размещения ринзеров Ø120 мм
            val maxRinsers = (width / 120) * (depth / 120)

            if (rinserCount > maxRinsers) {
                showMessage(
                    "Для $rinserCount ринзеров Ø120 мм " +
                            "недостаточно места. " +
                            "По размерам помещается не более " +
                            "$maxRinsers шт."
                )
                return@apply
            }

            // Создание или редактирование каплесборника
            val tray = DripTraySpec(
                id = editingId
                    ?: UUID.randomUUID().toString(),
                widthMm = width,
                depthMm = depth,
                rinserCount = rinserCount
            )

            val existing = existingTrays

            val candidate = existing.toMutableList()

            val editIndex = candidate.indexOfFirst {
                it.id == tray.id
            }

            if (editIndex >= 0) {
                candidate[editIndex] = tray
            } else {
                candidate.add(tray)
            }

            // Проверка свободного пространства столешницы
            val placementError =
                CountertopPlacementValidator.validate(
                    stationWidthMm = stationWidth,
                    stationDepthMm = stationDepth,
                    solidSinkType = solidSinkType,
                    isCustomIceBath = isCustomIceBath,
                    customIceBathWidthMm = customIceBathWidthMm,
                    customIceBathDepthMm = customIceBathDepthMm,
                    isWeldedSinkAdded = isWeldedSinkAdded,
                    weldedSinkWidthMm = weldedSinkWidthMm,
                    weldedSinkDepthMm = weldedSinkDepthMm,
                    dripTrays = candidate
                )

            if (placementError != null) {
                showMessage(placementError)
                return@apply
            }

            close()
            onResult(candidate)
        }
        host.show {
            AlertDialog(onDismissRequest = ::close,
                modifier = Modifier.safeDrawingPadding(),
                properties = DialogProperties(decorFitsSystemWindows = false),
                title = { DialogLabel(if (editingId == null) "Добавить каплесборник" else "Изменить каплесборник", 20) },
                text = { DripTrayBody(info, fields) },
                confirmButton = {
                    BudgetDialogActions(onApply = applyChanges, onCancel = ::close,
                        auxiliaryLabel = if (editingId != null) "Удалить" else null,
                        onAuxiliary = if (editingId != null) ({ deleting = true }) else null)
                }, containerColor = colorResource(R.color.surface))
            if (deleting && editingId != null) {
                val current = existingTrays.firstOrNull { it.id == editingId }
                AlertDialog(onDismissRequest = { deleting = false },
                    title = { DialogLabel("Что удалить?", 20) },
                    text = { Column {
                        if (current != null && current.rinserCount > 0) ModalTextButton("Удалить только ринзеры") {
                            close(); onResult(existingTrays.map { if (it.id == editingId) it.copy(rinserCount = 0) else it })
                        }
                        ModalTextButton("Удалить весь каплесборник") {
                            if (current == null) { deleting = false; showMessage("Каплесборник не найден") }
                            else { close(); onResult(existingTrays.filterNot { it.id == editingId }) }
                        }
                    } }, confirmButton = { ModalTextButton("Отмена") { deleting = false } },
                    containerColor = colorResource(R.color.surface))
            }
        }
    }
}
