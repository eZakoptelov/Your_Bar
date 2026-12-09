package com.example.yourbar.cart.presentation.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.yourbar.R
import com.example.yourbar.core.compose.OriginalText
import com.example.yourbar.core.compose.OriginalTheme
import kotlinx.coroutines.launch

private data class Category(val title: Int, val image: Int, val destination: Int)
private val categories = listOf(
    Category(R.string.budget, R.drawable.budget_station, R.id.calc_budget_fragment),
    Category(R.string.premium, R.drawable.img_premium, R.id.calc_premium_fragment),
    Category(R.string.perfectum, R.drawable.img_perfectum, R.id.calc_perfectum_fragment),
    Category(R.string.exclusive, R.drawable.img_exclusive, R.id.calc_exclusive_fragment)
)

@Composable
fun AssemblyScreen(onCalculate: (Int) -> Unit) {
    val pager = rememberPagerState { categories.size }
    val scope = rememberCoroutineScope()
    Column(Modifier.fillMaxSize().background(colorResource(R.color.surface))) {
        Row(Modifier.fillMaxWidth().height(48.dp).selectableGroup()) {
            categories.forEachIndexed { index, category ->
                val selected = pager.currentPage == index
                Box(Modifier.weight(1f).fillMaxSize().selectable(selected, role = Role.Tab,
                    onClick = { scope.launch { pager.animateScrollToPage(index) } }),
                    contentAlignment = Alignment.Center) {
                    OriginalText(stringResource(category.title), 14, bold = true,
                        colorId = if (selected) R.color.accent else R.color.text_secondary)
                    if (selected) Box(Modifier.align(Alignment.BottomCenter).width(56.dp).height(3.dp)
                        .background(colorResource(R.color.accent), RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp)))
                }
            }
        }
        HorizontalPager(state = pager, modifier = Modifier.weight(1f)) { index ->
            val category = categories[index]
            StationCategoryScreen(
                titleRes = category.title,
                imageRes = category.image,
                onCalculate = { onCalculate(category.destination) }
            )
        }
    }
}

@Preview(name = "Light", showBackground = true, widthDp = 393, heightDp = 740)
@Preview(name = "Dark", showBackground = true, widthDp = 393, heightDp = 740,
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AssemblyPreview() { OriginalTheme { AssemblyScreen {} } }
