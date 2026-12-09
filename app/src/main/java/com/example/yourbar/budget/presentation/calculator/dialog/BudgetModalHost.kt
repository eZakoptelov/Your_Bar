package com.example.yourbar.budget.presentation.calculator.dialog

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.dp
import com.example.yourbar.R
import com.example.yourbar.core.compose.OriginalText

/** Owns exactly one calculator overlay. No DialogFragment or legacy View is created. */
internal class BudgetModalHost {
    private var content by mutableStateOf<(@Composable () -> Unit)?>(null)
    private var generation by mutableStateOf(0)

    fun show(content: @Composable () -> Unit) {
        generation++
        this.content = content
    }

    fun dismiss() { content = null }

    @Composable
    fun Render() { val current = content; if (current != null) key(generation) { current() } }

    @OptIn(ExperimentalMaterial3Api::class)
    fun sheet(content: @Composable () -> Unit) = show {
        ModalBottomSheet(onDismissRequest = ::dismiss,
            // Forms must open expanded, so the IME cannot leave them at a half-height anchor.
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            contentWindowInsets = { WindowInsets.safeDrawing },
            containerColor = colorResource(R.color.surface), dragHandle = null) { content() }
    }

    fun choices(title: String, options: List<String>, cancel: String = "Отмена", onSelect: (Int) -> Unit) = show {
        AlertDialog(onDismissRequest = ::dismiss,
            title = { DialogLabel(title, 20) },
            text = { Column(Modifier.verticalScroll(rememberScrollState())) {
                options.forEachIndexed { index, text ->
                    OriginalText(text, 16, Modifier.fillMaxWidth().clickable { dismiss(); onSelect(index) }
                        .padding(vertical = 14.dp))
                }
            } },
            confirmButton = { ModalTextButton(cancel, ::dismiss) },
            containerColor = colorResource(R.color.surface))
    }

    fun confirm(title: String, message: String, positive: String, onConfirm: () -> Unit) = show {
        AlertDialog(onDismissRequest = ::dismiss, title = { DialogLabel(title, 20) },
            text = { DialogLabel(message, 16) },
            confirmButton = { ModalTextButton(positive) { dismiss(); onConfirm() } },
            dismissButton = { ModalTextButton("Отмена", ::dismiss) },
            containerColor = colorResource(R.color.surface))
    }
}

@Composable
internal fun ModalTextButton(label: String, onClick: () -> Unit) {
    TextButton(onClick = onClick) { OriginalText(label, 14, colorId = R.color.accent) }
}
