package com.example.yourbar.core.compose

import androidx.appcompat.content.res.AppCompatResources
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.platform.LocalConfiguration
import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.yourbar.R
import kotlin.math.roundToInt

@Composable
fun OriginalTheme(content: @Composable () -> Unit) {
    // Android resolves values-night according to the existing ThemeManager.
    val night = LocalConfiguration.current.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
    val base = if (night) darkColorScheme() else lightColorScheme()
    MaterialTheme(colorScheme = base.copy(
        primary = colorResource(R.color.accent),
        primaryContainer = colorResource(R.color.accent_container),
        onPrimaryContainer = colorResource(R.color.text_primary),
        secondary = colorResource(R.color.text_secondary),
        onPrimary = colorResource(R.color.on_accent),
        surface = colorResource(R.color.surface),
        onSurface = colorResource(R.color.text_primary),
        background = colorResource(R.color.surface_background),
        onBackground = colorResource(R.color.text_primary),
        surfaceVariant = colorResource(R.color.surface_variant),
        onSurfaceVariant = colorResource(R.color.text_secondary),
        outline = colorResource(R.color.outline),
        error = colorResource(R.color.danger),
        onError = colorResource(R.color.on_danger)
    ), content = content)
}

@Composable
fun OriginalText(text: String, size: Int, modifier: Modifier = Modifier,
    bold: Boolean = false, colorId: Int = R.color.text_primary,
    align: TextAlign? = null, spacing: Float = 0f) {
    Text(text = text, modifier = modifier, color = colorResource(colorId),
        style = TextStyle(fontSize = size.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            letterSpacing = (size * spacing).sp,
            platformStyle = PlatformTextStyle(includeFontPadding = true)),
        textAlign = align)
}

/** Draw the original XML layer-list at the actual Compose bounds, without approximating its gradient. */
@Composable
fun SteelButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier,
    height: Dp = 50.dp, size: Int = 16, spacing: Float = 0f, enabled: Boolean = true) {
    val context = LocalContext.current
    val drawable = remember(context) {
        requireNotNull(AppCompatResources.getDrawable(context, R.drawable.btn_steel_shiny)).mutate()
    }
    Box(modifier.height(height).clip(RoundedCornerShape(24.dp))
        .drawWithCache {
            drawable.setBounds(0, 0, this.size.width.roundToInt(), this.size.height.roundToInt())
            onDrawBehind { drawIntoCanvas { drawable.draw(it.nativeCanvas) } }
        }.clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center) {
        OriginalText(text, size, bold = true, colorId = R.color.steel_button_text,
            align = TextAlign.Center, spacing = spacing)
    }
}
