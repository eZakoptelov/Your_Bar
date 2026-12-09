package com.example.yourbar.cart.presentation.compose

import android.content.res.Configuration
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.yourbar.R
import com.example.yourbar.core.compose.OriginalText
import com.example.yourbar.core.compose.OriginalTheme
import com.example.yourbar.core.compose.SteelButton

/** Shared by the assembly pager and the existing standalone category destinations. */
@Composable
fun StationCategoryScreen(
    @StringRes titleRes: Int,
    @DrawableRes imageRes: Int,
    onCalculate: () -> Unit,
    titleStartMargin: Dp = 0.dp
) {
    val title = stringResource(titleRes)
    Box(Modifier.fillMaxSize().background(colorResource(R.color.surface))) {
        Image(
            painter = painterResource(imageRes),
            contentDescription = title,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Fit
        )
        Box(
            Modifier.align(Alignment.TopCenter).fillMaxWidth()
                .padding(start = titleStartMargin, top = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            OriginalText(title, 30, bold = true)
        }
        SteelButton(
            text = stringResource(R.string.calculate),
            onClick = onCalculate,
            modifier = Modifier.align(Alignment.BottomCenter)
                .padding(start = 24.dp, end = 24.dp, bottom = 35.dp).fillMaxWidth(),
            height = 50.dp,
            size = 22,
            spacing = 0.08f
        )
    }
}

/** Premium, Perfectum and Exclusive have no calculator logic in the original project. */
@Composable
fun CalculatorUnderDevelopmentScreen() {
    Column(Modifier.fillMaxSize()) {
        OriginalText(
            text = "В разработке....",
            size = 30,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp),
            bold = true
        )
        Image(
            painter = painterResource(R.drawable.v_razrabotke),
            contentDescription = "Иллюстрация: строители с инструментами",
            modifier = Modifier.weight(1f).fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 24.dp),
            alignment = Alignment.TopStart,
            contentScale = ContentScale.Fit
        )
    }
}

@Preview(name = "Budget — light", showBackground = true, widthDp = 393, heightDp = 740)
@Preview(name = "Budget — dark", showBackground = true, widthDp = 393, heightDp = 740,
    uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun CategoryPreview() {
    OriginalTheme {
        StationCategoryScreen(R.string.budget, R.drawable.budget_station, {}, 16.dp)
    }
}

@Preview(name = "Calculator — light", showBackground = true, widthDp = 393, heightDp = 740)
@Preview(name = "Calculator — dark", showBackground = true, widthDp = 393, heightDp = 740,
    uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun UnderDevelopmentPreview() {
    OriginalTheme { CalculatorUnderDevelopmentScreen() }
}
