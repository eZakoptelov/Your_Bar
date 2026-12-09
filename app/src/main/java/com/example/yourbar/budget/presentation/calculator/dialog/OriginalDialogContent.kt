package com.example.yourbar.budget.presentation.calculator.dialog

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.yourbar.R
import com.example.yourbar.core.compose.OriginalDropdown
import com.example.yourbar.core.compose.OriginalText
import com.example.yourbar.core.compose.OriginalTheme

@Composable
internal fun SheetContent(
    rounded: Boolean = false,
    footer: @Composable () -> Unit,
    content: @Composable () -> Unit
) {
    Column(
        Modifier.fillMaxWidth().background(colorResource(R.color.surface),
            if (rounded) RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp) else RoundedCornerShape(0.dp))
            .imePadding().padding(24.dp)
    ) {
        // Reserve space for actions first; only the form scrolls.
        Column(Modifier.fillMaxWidth().weight(1f, fill = false)
            .verticalScroll(rememberScrollState())) { content() }
        footer()
    }
}

@Composable
internal fun DialogGap(size: Int) = Spacer(Modifier.height(size.dp))

@Composable
internal fun DialogLabel(text: String, size: Int, bold: Boolean = false, secondary: Boolean = false) {
    OriginalText(text, size, bold = bold,
        colorId = if (secondary) R.color.text_secondary else R.color.text_primary)
}

@Composable
internal fun DialogItalic(text: String) {
    Text(text, color = colorResource(R.color.text_primary), style = TextStyle(
        fontSize = 14.sp, fontStyle = FontStyle.Italic,
        platformStyle = PlatformTextStyle(includeFontPadding = true)))
}

/** Selection and all radio controls are Compose. */
@Composable
internal fun <T> DialogChoices(
    options: List<Pair<T, String>>, selected: T, onSelect: (T) -> Unit,
    horizontal: Boolean = false, weighted: Boolean = false,
    enabled: Boolean = true, primaryTint: Boolean = true, bottomPadding: Int = 0
) {
    if (horizontal) {
        Row(Modifier.fillMaxWidth().selectableGroup()) {
            options.forEach { (value, label) ->
                DialogRadio(label, value == selected, { onSelect(value) },
                    if (weighted) Modifier.weight(1f) else Modifier,
                    enabled, primaryTint, bottomPadding)
            }
        }
    } else {
        Column(Modifier.fillMaxWidth().selectableGroup()) {
            options.forEach { (value, label) ->
                DialogRadio(label, value == selected, { onSelect(value) }, Modifier.fillMaxWidth(),
                    enabled, primaryTint, bottomPadding)
            }
        }
    }
}

@Composable
private fun DialogRadio(label: String, selected: Boolean, onSelect: () -> Unit,
                        modifier: Modifier, enabled: Boolean, primaryTint: Boolean, bottomPadding: Int) {
    val color = colorResource(if (primaryTint) R.color.text_primary else R.color.accent)
    val secondary = colorResource(if (primaryTint) R.color.text_primary else R.color.text_secondary)
    Row(modifier.heightIn(min = 48.dp)
        .selectable(selected = selected, enabled = enabled, role = Role.RadioButton, onClick = onSelect)
        .alpha(if (enabled) 1f else 0.4f).padding(bottom = bottomPadding.dp),
        verticalAlignment = Alignment.CenterVertically) {
        RadioButton(selected = selected, onClick = null, enabled = enabled,
            colors = RadioButtonDefaults.colors(selectedColor = color, unselectedColor = secondary))
        OriginalText(label, 14, Modifier.padding(start = 8.dp, end = 8.dp))
    }
}

/** Common footer for forms: optional secondary action above the main row. */
@Composable
internal fun BudgetDialogActions(
    onApply: () -> Unit,
    onCancel: (() -> Unit)? = null,
    auxiliaryLabel: String? = null,
    onAuxiliary: (() -> Unit)? = null,
    applyLabel: String = "Применить",
    applyEnabled: Boolean = true,
    filledApply: Boolean = false,
    countertop: Boolean = false
) {
    Column(Modifier.fillMaxWidth()) {
        if (auxiliaryLabel != null && onAuxiliary != null) {
            TextButton(onClick = onAuxiliary, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                OriginalText(auxiliaryLabel, 14, colorId = R.color.accent)
            }
        }
        Row(Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically) {
            if (onCancel != null) {
                TextButton(onClick = onCancel, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                    OriginalText("Отмена", if (filledApply) 16 else 14, colorId = R.color.accent)
                }
            }
            val applyModifier = Modifier.weight(1f).heightIn(min = if (filledApply) 50.dp else 48.dp)
            if (filledApply) {
                Button(onClick = onApply, modifier = applyModifier.alpha(if (applyEnabled) 1f else 0.4f),
                    enabled = applyEnabled, shape = RoundedCornerShape(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = colorResource(R.color.accent),
                        contentColor = colorResource(R.color.on_accent))) {
                    OriginalText(applyLabel, if (countertop) 16 else 18,
                        bold = !countertop, colorId = if (countertop) R.color.on_accent else R.color.text_primary)
                }
            } else {
                TextButton(onClick = onApply, enabled = applyEnabled, modifier = applyModifier) {
                    OriginalText(applyLabel, 14, colorId = R.color.accent)
                }
            }
        }
    }
}

internal class DimensionFields(width: String = "", depth: String = "", height: String = "") {
    var width by mutableStateOf(width)
    var depth by mutableStateOf(depth)
    var height by mutableStateOf(height)
    var widthError by mutableStateOf<String?>(null)
    var depthError by mutableStateOf<String?>(null)
    var heightError by mutableStateOf<String?>(null)
}

/** Scroll the focused field into the available viewport as the keyboard opens. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun Modifier.revealOnKeyboard(): Modifier {
    val requester = remember { BringIntoViewRequester() }
    var focused by remember { mutableStateOf(false) }
    val imeBottom = WindowInsets.ime.getBottom(LocalDensity.current)

    LaunchedEffect(focused, imeBottom) {
        if (focused && imeBottom > 0) {
            // Wait for the viewport to be laid out with the updated IME inset.
            withFrameNanos { }
            requester.bringIntoView()
        }
    }

    return this.bringIntoViewRequester(requester)
        .onFocusChanged { focused = it.isFocused }
}

/** Controlled Compose field: numeric keyboard, original length constraints and inline errors. */
@Composable
internal fun DialogNumber(label: String, value: String, onChange: (String) -> Unit,
                          maxLength: Int? = null, error: String? = null) {
    OutlinedTextField(value = value, onValueChange = { input ->
        val digits = input.filter { it in '0'..'9' }
        onChange(if (maxLength == null) digits else digits.take(maxLength))
    }, modifier = Modifier.fillMaxWidth().revealOnKeyboard(),
        label = { Text(label) }, singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        isError = error != null,
        supportingText = if (error == null) null else { { Text(error) } },
        textStyle = TextStyle(fontSize = 16.sp, platformStyle = PlatformTextStyle(includeFontPadding = true)),
        shape = RoundedCornerShape(4.dp))
}

@Composable
internal fun DimensionsBody(info: String, fields: DimensionFields) {
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp)) {
        DialogLabel(info, 13, secondary = true)
        DialogGap(16)
        DialogNumber("Ширина (мм)", fields.width, { fields.width = it }, 5)
        DialogGap(8)
        DialogNumber("Глубина (мм)", fields.depth, { fields.depth = it }, 5)
        DialogGap(8)
        DialogNumber("Высота (мм)", fields.height, { fields.height = it }, 5)
        DialogGap(8)
    }
}

internal class DripTrayFields(width: String, depth: String, addRinser: Boolean, count: Int) {
    var width by mutableStateOf(width)
    var depth by mutableStateOf(depth)
    var addRinser by mutableStateOf(addRinser)
    var count by mutableStateOf(count.coerceIn(0, 2))
}

@Composable
internal fun DripTrayBody(info: String, fields: DripTrayFields) {
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp)) {
        DialogLabel(info, 13, secondary = true)
        DialogGap(14)
        DialogNumber("Ширина каплесборника (мм)", fields.width, { fields.width = it }, 5)
        DialogGap(8)
        DialogNumber("Глубина каплесборника (мм)", fields.depth, { fields.depth = it }, 5)
        DialogGap(12)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = fields.addRinser, onCheckedChange = { fields.addRinser = it })
            OriginalText("Добавить стаканоомыватель (ринзер)", 14)
        }
        DialogGap(4)
        Box(Modifier.alpha(if (fields.addRinser) 1f else 0.55f)) {
            DialogLabel("Диаметр одного ринзера — 120 мм. Можно добавить до 3 шт.", 13, secondary = true)
        }
        DialogGap(8)
        OriginalDropdown(listOf("1 шт.", "2 шт.", "3 шт."), fields.count,
            { fields.count = it }, Modifier.fillMaxWidth(), enabled = fields.addRinser)
        DialogGap(12)
        DialogLabel("Каплесборник состоит из ванночки и вставной перфорированной поверхности. Обе детали: AISI 430, толщина 1 мм. Высота борта — 30 мм.", 12, secondary = true)
    }
}

@Composable
internal fun DimensionsAlert(title: String, info: String, fields: DimensionFields,
    onDismiss: () -> Unit, onReset: () -> Unit, onApply: () -> Unit) {
    AlertDialog(onDismissRequest = onDismiss,
        modifier = Modifier.safeDrawingPadding(),
        properties = DialogProperties(decorFitsSystemWindows = false),
        title = { DialogLabel(title, 20) },
        text = { DimensionsBody(info, fields) },
        confirmButton = {
            BudgetDialogActions(onApply = onApply, onCancel = onDismiss,
                auxiliaryLabel = "Сбросить (по умолчанию)", onAuxiliary = onReset)
        }, containerColor = colorResource(R.color.surface))
}


@Preview(name = "Budget fields — light", showBackground = true, widthDp = 360)
@Preview(name = "Budget fields — dark", showBackground = true, widthDp = 360,
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun BudgetDialogFieldsPreview() {
    OriginalTheme {
        val fields = remember { DripTrayFields("300", "250", true, 0) }
        DripTrayBody("Полезная область станции: 1100×500 мм.", fields)
    }
}
