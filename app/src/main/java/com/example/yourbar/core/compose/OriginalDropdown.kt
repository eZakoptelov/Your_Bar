package com.example.yourbar.core.compose

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.yourbar.R

@Composable
internal fun OriginalDropdown(options: List<String>, selected: Int, onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier, enabled: Boolean = true) {
    var expanded by remember { mutableStateOf(false) }
    val arrowColor = colorResource(R.color.text_secondary)
    Box(modifier, propagateMinConstraints = true) {
        Row(Modifier.heightIn(min = 30.dp).alpha(if (enabled) 1f else 0.45f)
            .clickable(enabled = enabled, role = Role.Button) { expanded = true }
            .padding(horizontal = 8.dp), horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically) {
            OriginalText(options.getOrElse(selected) { "" }, 16)
            Canvas(Modifier.padding(start = 8.dp).size(12.dp)) {
                val triangle = Path().apply { moveTo(0f, size.height * 0.33f); lineTo(size.width, size.height * 0.33f); lineTo(size.width / 2f, size.height * 0.67f); close() }
                drawPath(triangle, arrowColor)
            }
        }
        DropdownMenu(expanded = expanded && enabled, onDismissRequest = { expanded = false },
            containerColor = colorResource(R.color.surface)) {
            options.forEachIndexed { index, text ->
                DropdownMenuItem(text = { OriginalText(text, 16) }, onClick = { expanded = false; onSelect(index) })
            }
        }
    }
}
