package com.example.yourbar.budget.presentation.compose

import android.graphics.Bitmap
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.sp
import com.example.yourbar.R
import kotlin.math.roundToInt

/** Compose owns layout, input, accessibility and animation. Cache software artwork so the
 * original BlurMaskFilter glow is retained even on hardware-accelerated Compose surfaces. */
@Composable
internal fun OriginalBudgetButton(state: BudgetButtonState, onClick: () -> Unit, modifier: Modifier) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.985f else 1f,
        tween(120, easing = Easing { fraction -> 1f - (1f - fraction) * (1f - fraction) }), label = "Metal press")
    val active = state.active == true
    val defaultNeon = colorResource(R.color.accent).toArgb()
    val defaultText = colorResource(R.color.metal_button_text).toArgb()
    val neon = when (state.active) { true -> 0xFF00E676.toInt(); false -> 0xFF5149C9.toInt(); null -> defaultNeon }
    val textColor = when (state.active) { true -> android.graphics.Color.WHITE; false -> 0xFF20202A.toInt(); null -> defaultText }
    val title = state.title
    val density = LocalDensity.current
    val textPx = with(density) { 20.sp.toPx() }
    Box(modifier.graphicsLayer { scaleX = scale; scaleY = scale }
        .semantics { contentDescription = title }
        .clickable(interactionSource = interaction, indication = null, role = Role.Button, onClick = onClick)) {
        Box(Modifier.matchParentSize().drawWithCache {
            val w = size.width.roundToInt().coerceAtLeast(1)
            val h = size.height.roundToInt().coerceAtLeast(1)
            val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            BudgetButtonArtwork(w, h, density.density, title, active, neon, textColor, textPx)
                .draw(android.graphics.Canvas(bitmap))
            val artwork = bitmap.asImageBitmap()
            onDrawBehind { drawImage(artwork) }
        })
    }
}
