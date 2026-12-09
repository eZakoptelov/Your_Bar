package com.example.yourbar.cart.presentation.compose

import android.content.res.Configuration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.yourbar.R
import com.example.yourbar.budget.domain.calculator.models.DripTraySpec
import com.example.yourbar.cart.domain.CartItem
import com.example.yourbar.core.compose.OriginalText
import com.example.yourbar.core.compose.OriginalTheme

@Composable
fun CartItemList(
    items: List<CartItem>,
    isAdmin: Boolean,
    onOpen: (CartItem) -> Unit,
    onEdit: (CartItem) -> Unit,
    onRemove: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        // XML item margins: 16dp on both sides, 8dp after every item.
        // RecyclerView additionally had 16dp of bottom padding.
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp)
    ) {
        items(items = items, key = { it.id }) { item ->
            CartItemCard(
                item = item,
                isAdmin = isAdmin,
                onOpen = { onOpen(item) },
                onEdit = { onEdit(item) },
                onRemove = { onRemove(item.id) },
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }
    }
}

/** Compose counterpart of item_cart.xml; retains the original information hierarchy. */
@Composable
fun CartItemCard(
    item: CartItem,
    isAdmin: Boolean,
    onOpen: () -> Unit,
    onEdit: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    val details = remember(item, isAdmin) { item.cardDetails(isAdmin) }
    Surface(
        onClick = onOpen,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = colorResource(R.color.surface),
        tonalElevation = 0.dp,
        shadowElevation = 2.dp
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            OriginalText(item.displayName, 18, bold = true)
            OriginalText(details, 14, Modifier.padding(top = 4.dp))

            // The original weight block retains its top margin even when its children are GONE.
            Spacer(Modifier.height(8.dp))
            if (isAdmin) {
                OriginalText("AISI 430: ${"%.1f".format(item.weightAisi430Kg)} кг", 16, bold = true)
                OriginalText("AISI 304: ${"%.1f".format(item.weightAisi304Kg)} кг", 16,
                    Modifier.padding(top = 2.dp), bold = true)
                OriginalText(
                    if (item.isBlenderShelfAdded) "Полка для блендера: включена"
                    else "Полка для блендера: не включена",
                    14,
                    Modifier.padding(top = 6.dp),
                    colorId = if (item.isBlenderShelfAdded) R.color.color_gray_inactive
                    else android.R.color.darker_gray
                )
            }
            Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                CartCardAction("Изменить", R.color.info_accent, onEdit)
                Spacer(Modifier.weight(1f))
                CartCardAction(stringResource(R.string.delete), R.color.danger, onRemove)
            }
        }
    }
}

@Composable
private fun CartCardAction(label: String, colorId: Int, onClick: () -> Unit) {
    TextButton(
        onClick = onClick,
        colors = ButtonDefaults.textButtonColors(contentColor = colorResource(colorId)),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(label, style = TextStyle(
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.1.sp,
            lineHeight = 20.sp,
            platformStyle = PlatformTextStyle(includeFontPadding = true)
        ))
    }
}

private fun previewItem() = CartItem(
    id = "preview-station", name = "Бюджет", widthMm = 1500, depthMm = 600,
    heightMm = 850, steelType = "AISI 304", thicknessMm = 1.0, pocketsCount = 2,
    totalWeightKg = 35.6, weightAisi304Kg = 23.3, weightAisi430Kg = 12.3,
    pipeMeters = 8.5, isBlenderShelfAdded = true, faucetHoleCount = 1,
    solidSinkType = "SINK_400x400",
    dripTrays = listOf(DripTraySpec(widthMm = 300, depthMm = 200, rinserCount = 1))
)

@Preview(name = "User / Light", showBackground = true, widthDp = 393)
@Preview(name = "User / Dark", showBackground = true, widthDp = 393, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun UserCartItemPreview() {
    OriginalTheme {
        Surface(color = colorResource(R.color.surface)) {
            CartItemCard(previewItem(), false, {}, {}, {}, Modifier.padding(16.dp))
        }
    }
}

@Preview(name = "Admin / Light", showBackground = true, widthDp = 393)
@Preview(name = "Admin / Dark", showBackground = true, widthDp = 393, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AdminCartItemPreview() {
    OriginalTheme {
        Surface(color = colorResource(R.color.surface)) {
            CartItemCard(previewItem(), true, {}, {}, {}, Modifier.padding(16.dp))
        }
    }
}
