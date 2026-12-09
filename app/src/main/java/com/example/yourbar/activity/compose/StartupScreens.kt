package com.example.yourbar.activity.compose

import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.yourbar.R
import com.example.yourbar.core.compose.OriginalText
import com.example.yourbar.core.compose.OriginalTheme

@Composable
fun SplashScreen(modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier.fillMaxSize().background(colorResource(R.color.surface))) {
        // Original XML: 395 × 416dp, 150dp top padding, 250dp gap, 10dp bottom margin.
        // On shorter screens, reduce the empty gap before clipping the credit text.
        val imageHeight = minOf(416.dp, (maxHeight - 64.dp).coerceAtLeast(0.dp))
        val imageTopPadding = minOf(150.dp, imageHeight * (150f / 416f))
        val gap = minOf(250.dp, (maxHeight - imageHeight - 64.dp).coerceAtLeast(0.dp))
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(R.drawable.finist),
                contentDescription = "Заставка",
                modifier = Modifier.size(395.dp, imageHeight).padding(top = imageTopPadding),
                contentScale = ContentScale.Fit
            )
            Spacer(Modifier.height(gap))
            OriginalText(
                "Software by  github.com/eZakoptelov", 16,
                Modifier.padding(bottom = 10.dp),
                colorId = R.color.text_secondary,
                align = TextAlign.Center
            )
        }
    }
}

@Composable
fun LoginScreen(backgroundId: Int, message: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize().background(colorResource(R.color.surface)),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(backgroundId),
            contentDescription = null,
            modifier = Modifier.matchParentSize(),
            contentScale = ContentScale.Crop
        )
        Text(
            text = message,
            style = TextStyle(
                color = colorResource(R.color.text_on_dark),
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                platformStyle = PlatformTextStyle(includeFontPadding = true),
                shadow = Shadow(Color(0x80000000), Offset(2f, 2f), 8f)
            )
        )
    }
}

@Preview(name = "Splash light", showBackground = true, widthDp = 393, heightDp = 800)
@Preview(name = "Splash dark", showBackground = true, widthDp = 393, heightDp = 800,
    uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SplashPreview() {
    OriginalTheme { SplashScreen() }
}

@Preview(name = "Welcome light", showBackground = true, widthDp = 393, heightDp = 800)
@Preview(name = "Welcome dark", showBackground = true, widthDp = 393, heightDp = 800,
    uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun LoginPreview() {
    OriginalTheme { LoginScreen(R.drawable.bg_login, welcomeMessage(10, "Александр")) }
}
