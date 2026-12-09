package com.example.yourbar.cart.presentation.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.yourbar.R
import com.example.yourbar.cart.presentation.viewmodel.CartUiState
import com.example.yourbar.core.compose.OriginalText
import com.example.yourbar.core.compose.OriginalTheme
import com.example.yourbar.core.compose.SteelButton

@Composable
fun CartScreen(state: CartUiState, onMarkup: (Double) -> Unit, onDiscount: (Double) -> Unit,
    onClear: () -> Unit, itemList: @Composable (Modifier) -> Unit) {
    var markup by remember { mutableStateOf("") }
    var discount by remember { mutableStateOf("") }
    var restored by remember { mutableStateOf(false) }
    LaunchedEffect(state.isLoading) {
        if (!state.isLoading && !restored) {
            markup = state.markupPercent.takeIf { it != 0.0 }?.toString().orEmpty()
            discount = state.discountPercent.takeIf { it != 0.0 }?.toString().orEmpty()
            restored = true
        }
    }
    Box(Modifier.fillMaxSize().background(colorResource(R.color.surface)).imePadding()) {
        Column(Modifier.fillMaxSize()) {
            OriginalText("Корзина", 30, Modifier.padding(start = 16.dp, top = 6.dp), bold = true)
            if (state.items.isEmpty()) {
                Spacer(Modifier.weight(1f))
            } else {
                itemList(Modifier.weight(1f).fillMaxWidth().padding(top = 16.dp))
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(colorResource(R.color.divider)))
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 2.dp)) {
                PercentageRow("Надбавка:", markup, {
                    markup = it
                    onMarkup(parsePercentage(it))
                }, ImeAction.Next)
                Spacer(Modifier.height(4.dp))
                PercentageRow("Скидка:", discount, {
                    discount = it
                    onDiscount(parsePercentage(it))
                }, ImeAction.Done)
            }
            val total = buildString {
                append("Стоимость: ${"%.0f".format(state.totalPrice)} ₽")
                if (state.markupPercent > 0) append(" (+${"%.0f".format(state.markupPercent)}%)")
                if (state.discountPercent > 0) append(" (скидка ${"%.0f".format(state.discountPercent)}%)")
            }
            OriginalText(total, 20, Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp), bold = true)
            SteelButton("Очистить корзину", onClear, Modifier.padding(start = 24.dp, end = 24.dp, bottom = 16.dp).fillMaxWidth(),
                enabled = state.items.isNotEmpty())
        }
        if (state.items.isEmpty()) OriginalText("Корзина пуста", 18,
            Modifier.align(Alignment.Center), colorId = R.color.text_hint)
    }
}

private fun parsePercentage(value: String): Double = value.trim().replace(',', '.').toDoubleOrNull()
    ?.takeIf { it.isFinite() } ?: 0.0

@Composable
private fun PercentageRow(label: String, value: String, onChange: (String) -> Unit, imeAction: ImeAction) {
    val ink = colorResource(R.color.text_primary)
    val underline = colorResource(R.color.text_secondary)
    Row(Modifier.fillMaxWidth().height(44.dp), verticalAlignment = Alignment.CenterVertically) {
        OriginalText(label, 16, bold = true)
        Spacer(Modifier.width(12.dp))
        BasicTextField(value, onValueChange = { next ->
            if (next.matches(Regex("[0-9]*[.,]?[0-9]*"))) onChange(next)
        }, modifier = Modifier.width(80.dp), singleLine = true,
            textStyle = TextStyle(color = ink, fontSize = 16.sp, textAlign = TextAlign.Center,
                platformStyle = PlatformTextStyle(includeFontPadding = true)),
            cursorBrush = SolidColor(colorResource(R.color.accent)),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = imeAction),
            decorationBox = { inner ->
                Column(Modifier.fillMaxWidth().padding(horizontal = 4.dp)) {
                    Box(Modifier.fillMaxWidth().height(28.dp), contentAlignment = Alignment.Center) {
                        if (value.isEmpty()) OriginalText("0", 16, colorId = R.color.text_hint)
                        inner()
                    }
                    Box(Modifier.fillMaxWidth().height(1.dp).background(underline))
                }
            })
        Spacer(Modifier.width(4.dp))
        OriginalText("%", 16, bold = true)
    }
}

@Preview(name = "Light", showBackground = true, widthDp = 393, heightDp = 740)
@Preview(name = "Dark", showBackground = true, widthDp = 393, heightDp = 740,
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun CartPreview() { OriginalTheme { CartScreen(CartUiState(isLoading = false), {}, {}, {}) {} } }
