package com.example.yourbar.budget.presentation.compose

import android.util.TypedValue
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.yourbar.R
import com.example.yourbar.core.compose.OriginalDropdown
import com.example.yourbar.core.compose.OriginalText
import com.example.yourbar.core.compose.OriginalTheme
import com.example.yourbar.core.compose.SteelButton

/** Original screen geometry, now driven by Compose snapshot state.  */
@Composable
internal fun BudgetCalculatorScreen(
    state: BudgetScreenState,
    onAction: (BudgetAction) -> Unit,
    onFaucetHoles: (Int) -> Unit,
    onBackBoards: (Int) -> Unit
) {
    val density = LocalDensity.current
    val context = LocalContext.current
    val toolbarHeight = remember(context, density) {
        val value = TypedValue()
        if (context.theme.resolveAttribute(androidx.appcompat.R.attr.actionBarSize, value, true) &&
            value.type == TypedValue.TYPE_DIMENSION) {
            with(density) { TypedValue.complexToDimension(value.data, context.resources.displayMetrics).toDp() }
        } else 56.dp
    }
    val toolbarPx = with(density) { toolbarHeight.toPx() }
    var toolbarOffset by remember(toolbarPx) { mutableFloatStateOf(0f) }
    val toolbarScroll = remember(toolbarPx) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                // Matches the original AppBarLayout scroll|enterAlways flags.
                val previous = toolbarOffset
                toolbarOffset = (previous + available.y).coerceIn(-toolbarPx, 0f)
                return Offset(0f, toolbarOffset - previous)
            }
        }
    }
    val scroll = rememberScrollState()
    val surface = colorResource(R.color.surface)
    val fadeZonePx = with(density) { 220.dp.toPx() }
    val buttonStepPx = with(density) { 105.dp.toPx() }

    Column(Modifier.fillMaxSize().background(surface).nestedScroll(toolbarScroll)) {
        Box(
            Modifier.fillMaxWidth()
                .height(with(density) { (toolbarPx + toolbarOffset).toDp() })
                .clipToBounds()
        ) {
            Box(
                Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                    .wrapContentHeight(Alignment.Bottom, unbounded = true)
                    .height(toolbarHeight),
                contentAlignment = Alignment.Center
            ) {
                OriginalText(stringResource(R.string.budget), 30, bold = true)
            }
        }
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(scroll).padding(bottom = 128.dp)) {
            BudgetAction.entries.filter { it != BudgetAction.AddToCart }.forEachIndexed { index, action ->
                Spacer(Modifier.height(if (index == 0) 4.dp else 15.dp))
                OriginalBudgetButton(
                    state = state.button(action),
                    onClick = { onAction(action) },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(90.dp)
                        .graphicsLayer {
                            // Same 220 dp fade zone, 0.6 minimum scale and 0.35 minimum alpha.
                            val fraction = budgetScrollFraction(index * buttonStepPx, scroll.value.toFloat(), fadeZonePx)
                            scaleX = 0.6f + 0.4f * fraction
                            scaleY = scaleX
                            alpha = 0.35f + 0.65f * fraction
                            transformOrigin = TransformOrigin(0.5f, 0f)
                        }
                )
            }
            // The original constraints place the spinner 4 dp above the first label and 8 dp above the second.
            Box(Modifier.fillMaxWidth().height(92.dp).padding(horizontal = 16.dp)) {
                OriginalText("Отверстия для смесителя:", 18,
                    Modifier.align(Alignment.TopStart).offset(y = 16.dp).height(30.dp), bold = true)
                OriginalCountSpinner(state.faucetHoles, 5, onFaucetHoles,
                    Modifier.align(Alignment.TopEnd).offset(y = 12.dp).height(30.dp))
                OriginalText("Задний борт:", 18,
                    Modifier.align(Alignment.TopStart).offset(y = 62.dp).height(30.dp), bold = true)
                OriginalCountSpinner(state.backBoards, 3, onBackBoards,
                    Modifier.align(Alignment.TopEnd).offset(y = 54.dp).height(30.dp))
            }
            BudgetResult.entries.forEach { result ->
                val line = state.result(result)
                if (line.visible) {
                    OriginalText(line.text, 18, Modifier.padding(start = 16.dp, top = result.topMargin.dp),
                        bold = result.bold)
                }
            }
            if (state.save.visible) {
                SteelButton(state.save.text, { onAction(BudgetAction.AddToCart) },
                    Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = 16.dp),
                    height = 50.dp, size = 18, spacing = 0.08f)
            }
        }
    }
}

@Composable
private fun OriginalCountSpinner(selected: Int, maximum: Int, onSelect: (Int) -> Unit, modifier: Modifier) {
    OriginalDropdown((0..maximum).map { "$it шт" }, selected, onSelect, modifier)
}

@Preview(name = "Budget — light", showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun BudgetLightPreview() {
    OriginalTheme {
        val state = remember { BudgetScreenState() }
        BudgetCalculatorScreen(state, {}, {}, {})
    }
}

@Preview(name = "Budget — dark, configured", showBackground = true, widthDp = 360, heightDp = 740,
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun BudgetDarkPreview() {
    OriginalTheme {
        val state = remember { BudgetScreenState().apply {
            button(BudgetAction.StationParameters).setStationParameters(1500, 600, 900)
            button(BudgetAction.AddShelfForBlender).setButtonState("Полка для блендера: 300 мм", true)
            button(BudgetAction.AddAdditionalPocket).setButtonState("Карман: 1 шт, 1200 мм", true)
        } }
        BudgetCalculatorScreen(state, {}, {}, {})
    }
}
