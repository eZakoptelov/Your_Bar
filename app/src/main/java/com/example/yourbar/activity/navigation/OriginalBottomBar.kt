package com.example.yourbar.activity.navigation

import androidx.appcompat.content.res.AppCompatResources
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.yourbar.R
import com.example.yourbar.core.compose.OriginalTheme
import kotlin.math.roundToInt

/** Compose rendering of the original flat, always-labelled bottom navigation. */
@Composable
internal fun OriginalBottomBar(isAdmin: Boolean, selected: BottomTab, onSelect: (BottomTab) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth().background(colorResource(R.color.surface))
            .heightIn(min = 56.dp).selectableGroup(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.Center
    ) {
        visibleBottomTabs(isAdmin).forEach { tab ->
            val checked = selected == tab
            val colorId = if (checked) R.color.accent else R.color.text_secondary
            Column(
                modifier = Modifier.weight(1f).heightIn(min = 56.dp)
                    .selectable(selected = checked, interactionSource = null, indication = null,
                        role = Role.Tab, onClick = { onSelect(tab) })
                    .padding(top = 12.dp, bottom = 16.dp, start = 2.dp, end = 2.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                OriginalBottomIcon(tab.iconId, colorId)
                Text(
                    text = stringResource(tab.titleId),
                    color = colorResource(colorId),
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = TextStyle(
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        letterSpacing = 0.5.sp,
                        fontWeight = if (checked) FontWeight.Bold else FontWeight.Medium,
                        platformStyle = PlatformTextStyle(includeFontPadding = true)
                    )
                )
            }
        }
    }
}

/** Render the actual original Android vector, including the complex work-price icon. */
@Composable
private fun OriginalBottomIcon(iconId: Int, colorId: Int) {
    val context = LocalContext.current
    val tint = colorResource(colorId).toArgb()
    val drawable = remember(context, iconId, tint) {
        requireNotNull(AppCompatResources.getDrawable(context, iconId)).mutate().apply { setTint(tint) }
    }
    Box(Modifier.size(16.dp).drawWithCache {
        val width = drawable.intrinsicWidth.coerceAtLeast(1).toFloat()
        val height = drawable.intrinsicHeight.coerceAtLeast(1).toFloat()
        val scale = minOf(size.width / width, size.height / height)
        val w = (width * scale).roundToInt()
        val h = (height * scale).roundToInt()
        val x = ((size.width - w) / 2f).roundToInt()
        val y = ((size.height - h) / 2f).roundToInt()
        drawable.setBounds(x, y, x + w, y + h)
        onDrawBehind { drawIntoCanvas { drawable.draw(it.nativeCanvas) } }
    })
}

@Preview(name = "User / Light", widthDp = 393, showBackground = true)
@Composable
private fun UserBottomBarPreview() = OriginalTheme {
    OriginalBottomBar(false, BottomTab.Assembly, {})
}

@Preview(name = "User / Dark", widthDp = 393, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun UserDarkBottomBarPreview() = OriginalTheme {
    OriginalBottomBar(false, BottomTab.Cart, {})
}

@Preview(name = "Admin / Light", widthDp = 393, showBackground = true)
@Composable
private fun AdminBottomBarPreview() = OriginalTheme {
    OriginalBottomBar(true, BottomTab.WorkPrice, {})
}

@Preview(name = "Admin / Dark", widthDp = 393, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun AdminDarkBottomBarPreview() = OriginalTheme {
    OriginalBottomBar(true, BottomTab.Profile, {})
}
