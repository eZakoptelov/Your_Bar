package com.example.yourbar.core.compose

import androidx.appcompat.content.res.AppCompatResources
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.yourbar.R
import kotlin.math.roundToInt

/** Original underline drawable, drawn at Compose bounds without embedding a View. */
@Composable
fun OriginalPriceField(
    value: String,
    onValueChange: (String) -> Unit,
    description: String,
    modifier: Modifier = Modifier,
    decimal: Boolean = true,
    hint: String = "",
    size: Int = 18,
    colorId: Int = R.color.input_value
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val underline = remember(context) {
        requireNotNull(AppCompatResources.getDrawable(context, R.drawable.bg_edit_text_underline)).mutate()
    }
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.semantics { contentDescription = description }.drawWithCache {
            underline.setBounds(0, 0, this.size.width.roundToInt(), this.size.height.roundToInt())
            onDrawBehind { drawIntoCanvas { underline.draw(it.nativeCanvas) } }
        },
        singleLine = true,
        textStyle = TextStyle(
            color = colorResource(colorId), fontSize = size.sp, fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center, platformStyle = PlatformTextStyle(includeFontPadding = true)
        ),
        cursorBrush = SolidColor(colorResource(R.color.accent)),
        keyboardOptions = KeyboardOptions(
            keyboardType = if (decimal) KeyboardType.Decimal else KeyboardType.Number,
            imeAction = ImeAction.Done
        ),
        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
        decorationBox = { inner ->
            Box(Modifier.fillMaxWidth().padding(top = if (decimal) 6.dp else 0.dp, bottom = 6.dp),
                contentAlignment = Alignment.Center) {
                if (value.isEmpty() && hint.isNotEmpty()) {
                    OriginalText(hint, size, bold = true, colorId = R.color.text_hint, align = TextAlign.Center)
                }
                Box(Modifier.fillMaxWidth(), propagateMinConstraints = true) { inner() }
            }
        }
    )
}
