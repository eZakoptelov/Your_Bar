package com.example.yourbar.budget.presentation.compose

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.yourbar.R
import com.example.yourbar.budget.domain.calculator.models.StationPart
import com.example.yourbar.cart.domain.CartItem
import com.example.yourbar.core.compose.OriginalText
import com.example.yourbar.core.compose.OriginalTheme
import java.text.DecimalFormat

@Composable
fun StationDetailsScreen(item: CartItem, isAdmin: Boolean, parts: List<StationPart>) {
    LazyColumn(
        Modifier.fillMaxSize().background(colorResource(R.color.surface)),
        contentPadding = PaddingValues(16.dp)
    ) {
        item {
            OriginalText(item.displayName, 26, bold = true)
            OriginalText("Габариты: ${item.widthMm}×${item.depthMm}×${item.heightMm} мм", 18,
                Modifier.padding(top = 4.dp), bold = true)
            if (isAdmin) {
                OriginalText("Общий вес: ${DecimalFormat("0.##").format(item.totalWeightKg)} кг", 18,
                    Modifier.padding(top = 2.dp), bold = true)
            }
            Spacer(Modifier.height(12.dp))
            Box(Modifier.fillMaxWidth().height(1.dp).background(colorResource(R.color.divider)))
            Spacer(Modifier.height(12.dp))
            OriginalText("Состав барной станции:", 18, bold = true)
        }
        items(parts) { part -> StationPartCard(part) }
        item { Spacer(Modifier.height(50.dp)) }
        if (parts.isEmpty()) {
            item { OriginalText("Нет данных о деталях", 14, Modifier.padding(top = 16.dp), colorId = R.color.text_secondary) }
        }
    }
}

@Composable
private fun StationPartCard(part: StationPart) {
    val content = part.presentationText()
    Surface(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
        color = colorResource(R.color.surface), shape = RoundedCornerShape(12.dp),
        tonalElevation = 0.dp, shadowElevation = 2.dp) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            OriginalText(content.title, 18, bold = true)
            content.dimensions?.let { OriginalText(it, 16, Modifier.padding(top = 4.dp), colorId = R.color.text_secondary) }
            content.material?.let { OriginalText(it, 16, Modifier.padding(top = 2.dp), colorId = R.color.text_secondary) }
            content.quantity?.let { OriginalText(it, 16, Modifier.padding(top = 2.dp), colorId = R.color.text_secondary) }
            content.weight?.let {
                Text(it, Modifier.padding(top = 2.dp), color = colorResource(R.color.text_secondary),
                    style = TextStyle(fontSize = 16.sp, fontStyle = FontStyle.Italic,
                        platformStyle = PlatformTextStyle(includeFontPadding = true)))
            }
        }
    }
}

@Preview(showBackground = true, name = "Parts light")
@Preview(showBackground = true, name = "Parts dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun StationPartsPreview() {
    OriginalTheme {
        StationDetailsScreen(CartItem(name = "Budget", widthMm = 1200, depthMm = 650,
            heightMm = 900, steelType = "AISI 304", thicknessMm = 1.2, pocketsCount = 1,
            totalWeightKg = 34.0, pipeMeters = 5.0), true,
            listOf(StationPart("Столешница", "1200×650 мм", "AISI 304", 1.2, 8.4),
                StationPart("Регулируемая опора", "—", "—", 0.0, 0.0, 4)))
    }
}
