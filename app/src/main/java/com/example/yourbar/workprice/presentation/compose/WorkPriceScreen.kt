package com.example.yourbar.workprice.presentation.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.yourbar.R
import com.example.yourbar.core.compose.OriginalPriceField
import com.example.yourbar.core.compose.OriginalText
import com.example.yourbar.core.compose.OriginalTheme
import com.example.yourbar.core.compose.isPriceInput
import com.example.yourbar.workprice.domain.WorkPriceItem
import kotlinx.coroutines.launch

private val workTabs = listOf("Сварочные работы", "Слесарные работы")

@Composable
fun WorkPriceScreen(welding: List<WorkPriceItem>, locksmith: List<WorkPriceItem>,
    onPriceChanged: (WorkPriceItem) -> Unit) {
    val pager = rememberPagerState { workTabs.size }
    val scope = rememberCoroutineScope()
    Column(Modifier.fillMaxSize().background(colorResource(R.color.surface)).imePadding()) {
        Row(Modifier.fillMaxWidth().height(48.dp).selectableGroup()) {
            workTabs.forEachIndexed { index, title ->
                val selected = pager.currentPage == index
                Box(Modifier.weight(1f).fillMaxSize().selectable(selected, role = Role.Tab,
                    onClick = { scope.launch { pager.animateScrollToPage(index) } }),
                    contentAlignment = Alignment.Center) {
                    OriginalText(title, 14, Modifier.padding(horizontal = 8.dp), bold = true,
                        colorId = if (selected) R.color.accent else R.color.text_secondary,
                        align = TextAlign.Center)
                    if (selected) Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(3.dp)
                        .background(colorResource(R.color.accent), RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp)))
                }
            }
        }
        HorizontalPager(state = pager, modifier = Modifier.weight(1f)) { index ->
            LazyColumn(Modifier.fillMaxSize()) {
                items(if (index == 0) welding else locksmith, key = { it.id }) { item ->
                    WorkPriceRow(item, onPriceChanged)
                }
            }
        }
    }
}

@Composable
private fun WorkPriceRow(item: WorkPriceItem, onPriceChanged: (WorkPriceItem) -> Unit) {
    var input by rememberSaveable(item.id) { mutableStateOf(item.price.takeIf { it > 0 }?.toString().orEmpty()) }
    var focused by remember { mutableStateOf(false) }
    var pendingPrice by rememberSaveable(item.id) { mutableStateOf<Int?>(null) }
    LaunchedEffect(item.price, focused) {
        // Ignore intermediate Room emissions until the last submitted edit is acknowledged.
        if (pendingPrice != null) {
            if (item.price == pendingPrice) pendingPrice = null
        } else if (!focused && (input.toIntOrNull() ?: 0) != item.price) {
            input = item.price.takeIf { it > 0 }?.toString().orEmpty()
        }
    }
    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            OriginalText(item.title, 16, bold = true)
            OriginalText(item.unit, 13, Modifier.padding(top = 2.dp), colorId = R.color.text_secondary)
        }
        OriginalPriceField(input, { next ->
            if (isPriceInput(next, decimal = false)) {
                val previous = input.toIntOrNull() ?: 0
                val updated = next.toIntOrNull() ?: 0
                input = next
                if (previous != updated) {
                    pendingPrice = updated
                    onPriceChanged(item.copy(price = updated))
                }
            }
        }, description = item.title, modifier = Modifier.width(100.dp).onFocusChanged { focused = it.hasFocus },
            decimal = false, size = 16, colorId = R.color.text_primary)
        OriginalText("₽", 16, Modifier.padding(start = 4.dp))
    }
}

@Preview(name = "Works Light", showBackground = true, widthDp = 393, heightDp = 740)
@Preview(name = "Works Dark", showBackground = true, widthDp = 393, heightDp = 740,
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun WorkPricePreview() {
    OriginalTheme {
        WorkPriceScreen(listOf(WorkPriceItem(1, "welding", "Сварка столешницы", "шт", 500),
            WorkPriceItem(2, "welding", "Сварка кармана для бутылок", "шт", 0)), emptyList()) {}
    }
}
