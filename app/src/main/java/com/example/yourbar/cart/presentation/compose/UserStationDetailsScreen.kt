package com.example.yourbar.cart.presentation.compose

import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.TextButton
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.appcompat.content.res.AppCompatResources
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.Role
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bumptech.glide.Glide
import com.example.yourbar.R
import com.example.yourbar.cart.domain.CartItem
import com.example.yourbar.core.compose.OriginalText
import com.example.yourbar.core.compose.OriginalTheme
import java.io.File

@Composable
fun UserStationDetailsScreen(
    item: CartItem,
    onAddPhoto: () -> Unit,
    onRemovePhoto: (String) -> Unit,
    onPrint: () -> Unit,
    onShare: () -> Unit
) {
    var previewPath by remember { mutableStateOf<String?>(null) }
    val paths = item.photoPaths.filter { File(it).isFile }
    Column(Modifier.fillMaxSize().background(colorResource(R.color.surface))
        .verticalScroll(rememberScrollState()).padding(20.dp)) {
        OriginalText(item.displayName, 20, Modifier.fillMaxWidth().padding(bottom = 8.dp), bold = true)
        OriginalText("Описание барной станции", 24, Modifier.fillMaxWidth().padding(bottom = 16.dp), bold = true)
        stationDescription(item).forEachIndexed { index, text ->
            OriginalText(text, 19, Modifier.fillMaxWidth().padding(vertical = 12.dp))
            if (index == 0) {
                Spacer(Modifier.height(1.dp))
                Box(Modifier.fillMaxWidth().height(4.dp).background(colorResource(R.color.outline)))
                Spacer(Modifier.height(2.dp))
            }
        }
        OriginalText("Фотографии станции", 20, Modifier.padding(top = 20.dp, bottom = 6.dp))
        OriginalText("Прикреплено фотографий: ${paths.size}", 14)
        Button(onClick = onAddPhoto, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
            OriginalText("Добавить фото", 14, colorId = R.color.on_accent)
        }
        paths.chunked(2).forEach { row ->
            Row(Modifier.fillMaxWidth()) {
                row.forEach { path ->
                    key(path) {
                        StationPhotoTile(path, { previewPath = it }, onRemovePhoto, Modifier.weight(1f))
                    }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = 24.dp, end = 24.dp),
            horizontalArrangement = Arrangement.End) {
            StationAction(R.drawable.ic_print, "Печать описания", onPrint)
            StationAction(R.drawable.ic_share, "Поделиться PDF", onShare)
        }
    }
    previewPath?.takeIf { it in paths }?.let { path ->
        AlertDialog(onDismissRequest = { previewPath = null },
            text = {
                StationPhoto(path, "Фотография барной станции", Modifier.fillMaxWidth()
                    .height((LocalConfiguration.current.screenHeightDp * 0.65f).dp), ContentScale.Fit)
            },
            confirmButton = { TextButton(onClick = { previewPath = null }) { OriginalText("Закрыть", 14, colorId = R.color.accent) } },
            containerColor = colorResource(R.color.surface))
    }

}

@Composable
private fun StationPhotoTile(path: String, onPreview: (String) -> Unit,
    onRemove: (String) -> Unit, modifier: Modifier = Modifier) {
    Box(modifier.padding(4.dp).height(150.dp).background(Color.LightGray)) {
        StationPhoto(path, "Фотография барной станции",
            Modifier.matchParentSize().clickable { onPreview(path) }, ContentScale.Crop)
        Box(Modifier.align(Alignment.TopEnd).size(36.dp).background(Color.White)
            .semantics { contentDescription = "Удалить фотографию" }.clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = LocalIndication.current,
                role = Role.Button,
                onClick = { onRemove(path) }
            ), contentAlignment = Alignment.Center) {
            val context = LocalContext.current
            val icon = remember(context) {
                AppCompatResources.getDrawable(context, android.R.drawable.ic_menu_close_clear_cancel)?.mutate()
            }
            Box(Modifier.size(24.dp).drawWithCache {
                icon?.setBounds(0, 0, size.width.toInt(), size.height.toInt())
                onDrawBehind { drawIntoCanvas { canvas -> icon?.draw(canvas.nativeCanvas) } }
            })
        }
    }
}

@Composable
private fun StationAction(iconRes: Int, description: String, onClick: () -> Unit) {
    val padding = with(LocalDensity.current) { 4f.toDp() }
    Image(painterResource(iconRes), description,
        modifier = Modifier.padding(start = 8.dp).size(72.dp)
            .clickable(role = Role.Button, onClick = onClick).padding(padding),
        contentScale = ContentScale.Fit)
}

/** Existing Glide handles decoding, EXIF orientation and memory cache; Compose renders the bitmap.
 * Request is sized to the actual viewport and disposed when the tile leaves composition. */
@Composable
private fun StationPhoto(path: String, description: String, modifier: Modifier, contentScale: ContentScale) {
    val context = LocalContext.current
    val density = LocalDensity.current
    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        val widthPx = with(density) { maxWidth.roundToPx() }.coerceIn(1, 2048)
        val heightPx = with(density) { maxHeight.roundToPx() }.coerceIn(1, 2048)
        var image by remember(path, widthPx, heightPx) { mutableStateOf<Bitmap?>(null) }
        DisposableEffect(context, path, widthPx, heightPx, contentScale) {
            val manager = Glide.with(context)
            val target = object : CustomTarget<Bitmap>(widthPx, heightPx) {
                override fun onResourceReady(resource: Bitmap, transition: Transition<in Bitmap>?) { image = resource }
                override fun onLoadCleared(placeholder: Drawable?) { image = null }
                override fun onLoadFailed(errorDrawable: Drawable?) { image = null }
            }
            val request = manager.asBitmap().load(File(path))
            if (contentScale == ContentScale.Crop) request.centerCrop().into(target)
            else request.fitCenter().into(target)
            onDispose { manager.clear(target) }
        }
        image?.let { bitmap ->
            Image(bitmap.asImageBitmap(), description, Modifier.matchParentSize(), contentScale = contentScale)
        }
    }
}

@Preview(showBackground = true, name = "Station light")
@Preview(showBackground = true, name = "Station dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun UserStationPreview() {
    OriginalTheme {
        UserStationDetailsScreen(CartItem(name = "Budget", widthMm = 1200, depthMm = 650,
            heightMm = 900, steelType = "AISI 304", thicknessMm = 1.2, pocketsCount = 1,
            totalWeightKg = 34.0, pipeMeters = 5.0, iceBathWidthMm = 400,
            iceBathDepthMm = 400, iceBathHeightMm = 300), {}, {}, {}, {})
    }
}
