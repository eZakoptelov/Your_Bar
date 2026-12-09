package com.example.yourbar.price.presentation.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.yourbar.R
import com.example.yourbar.core.compose.OriginalPriceField
import com.example.yourbar.core.compose.OriginalText
import com.example.yourbar.core.compose.OriginalTheme
import com.example.yourbar.core.compose.isPriceInput
import com.example.yourbar.price.domain.models.BudgetPrices

private val materialLabels = listOf(
    "AISI 304, цена за кг",
    "AISI 430, цена за кг",
    "Труба 25×25, цена за м",
    "Труба 40×40, цена за м",
    "Теплоизоляция, цена за м²",
    "Фанера, цена за м²",
    "Регулируемая опора, цена за шт",
    "Цельнотянутая Мойка 400×400 (h=250), цена за шт",
    "Цельнотянутая Мойка 400×500 (h=250), цена за шт",
    "Цельнотянутая Мойка 500×500 (h=250), цена за шт",
    "Цельнотянутая Мойка 500×400 (h=250), цена за шт",
    "Ринзер (Ø120 мм), цена за шт."
)

@Composable
fun PriceScreen(initialPrices: BudgetPrices, onSave: (BudgetPrices) -> Unit) {
    var fields by rememberSaveable { mutableStateOf(ArrayList(initialPrices.toPriceFields())) }
    val hint = stringResource(R.string.Enter_price)
    Column(Modifier.fillMaxSize().background(colorResource(R.color.surface)).imePadding()
        .verticalScroll(rememberScrollState()).padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 16.dp)) {
        OriginalText("Настройки цен:", 32, bold = true)
        materialLabels.forEachIndexed { index, label ->
            Row(Modifier.fillMaxWidth().padding(top = if (index == 0) 24.dp else 16.dp),
                verticalAlignment = Alignment.CenterVertically) {
                OriginalText(label, 16, Modifier.weight(0.55f), bold = true)
                OriginalPriceField(fields[index], { input ->
                    if (isPriceInput(input, decimal = true)) {
                        val next = ArrayList(fields)
                        next[index] = input
                        fields = next
                        onSave(next.toBudgetPrices())
                    }
                }, description = label, modifier = Modifier.weight(0.45f).padding(start = 8.dp), hint = hint)
            }
        }
    }
}

@Preview(name = "Materials Light", showBackground = true, widthDp = 393, heightDp = 740)
@Preview(name = "Materials Dark", showBackground = true, widthDp = 393, heightDp = 740,
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PricePreview() {
    OriginalTheme { PriceScreen(BudgetPrices(aisi304PerKg = 350.5, pipe25PerM = 120.0)) {} }
}
