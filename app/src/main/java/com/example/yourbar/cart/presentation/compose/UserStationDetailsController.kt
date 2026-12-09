package com.example.yourbar.cart.presentation.compose

import android.content.ClipData
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.Composable
import kotlinx.coroutines.CoroutineScope
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.drawable.Drawable
import android.media.ExifInterface
import android.net.Uri
import android.print.PrintAttributes
import android.print.PrintManager
import android.util.Base64
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import androidx.core.graphics.createBitmap
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.yourbar.R
import com.example.yourbar.cart.domain.CartItem
import com.example.yourbar.cart.domain.model.StationPhotoLimits
import com.example.yourbar.cart.presentation.viewmodel.UserStationDetailsViewModel
import java.io.ByteArrayOutputStream
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.widget.FrameLayout
import java.text.DecimalFormat
import android.graphics.pdf.PdfDocument
import com.example.yourbar.cart.presentation.fragment.StationImageSelector
import java.io.FileOutputStream

internal class UserStationDetailsController(
    private val activity: AppCompatActivity,
    private val viewModel: UserStationDetailsViewModel,
    initialItem: CartItem,
    private val scope: CoroutineScope,
    private val onItemUpdated: (CartItem) -> Unit
) {
    private val context: Context get() = activity
    private fun requireContext(): Context = context
    private var isAdded = true
    private var currentItem by mutableStateOf<CartItem?>(initialItem)

    // Temporary off-screen renderer for the existing print/PDF implementation.
    private var activePrintWebView: WebView? = null
    private val documentWebViews = mutableSetOf<WebView>()

    private data class PrintImageLayer(
        val key: String,
        val dataUri: String,
        val width: Int,
        val height: Int
    )

    @Composable
    fun Render(launchPicker: (PickVisualMediaRequest) -> Unit) {
        currentItem?.let { item ->
            UserStationDetailsScreen(
                item = item,
                onAddPhoto = { pickPhotos(launchPicker) },
                onRemovePhoto = ::removePhoto,
                onPrint = { currentItem?.let(::printStationDetails) },
                onShare = { currentItem?.let(::shareStationPdf) }
            )
        }
    }

    private fun pickPhotos(launchPicker: (PickVisualMediaRequest) -> Unit) {
        val current = currentItem ?: return
        if (current.photoPaths.size >= StationPhotoLimits.MAX_PHOTOS_PER_STATION) {
            Toast.makeText(
                requireContext(),
                "Можно прикрепить не более ${StationPhotoLimits.MAX_PHOTOS_PER_STATION} фотографий",
                Toast.LENGTH_LONG
            ).show()
        } else {
            launchPicker(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }
    }

    fun handleSelectedPhotos(uris: List<Uri>) {
        if (uris.isEmpty()) return

        val item = currentItem ?: return
        val availableSlots =
            StationPhotoLimits.MAX_PHOTOS_PER_STATION - item.photoPaths.size

        if (availableSlots <= 0) {
            Toast.makeText(
                requireContext(),
                "Достигнут лимит фотографий для этой станции",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        val selectedUris = uris.take(availableSlots)

        scope.launch {
            val results = selectedUris.map { uri ->
                runCatching {
                    viewModel.copyPhoto(item.id, uri.toString())
                }
            }
            val savedPaths = results.mapNotNull { it.getOrNull() }

            if (savedPaths.isEmpty()) {
                Toast.makeText(
                    requireContext(),
                    "Не удалось сохранить выбранные фотографии",
                    Toast.LENGTH_LONG
                ).show()
                return@launch
            }

            val updatedItem = item.copy(
                photoPaths = item.photoPaths + savedPaths
            )

            try {
                viewModel.updateItem(updatedItem)

                currentItem = updatedItem
                onItemUpdated(updatedItem)

                val failedCount = results.count { it.isFailure }
                val message = if (failedCount == 0) {
                    "Фотографии сохранены"
                } else {
                    "Сохранено фотографий: ${savedPaths.size}. " +
                            "Не удалось добавить: $failedCount"
                }

                Toast.makeText(
                    requireContext(),
                    message,
                    Toast.LENGTH_SHORT
                ).show()
            } catch (_: Exception) {
                savedPaths.forEach { path ->
                    try {
                        viewModel.deletePhoto(path)
                    } catch (_: Exception) {
                        // Keep the original save error as the user-facing result.
                    }
                }
                Toast.makeText(
                    requireContext(),
                    "Не удалось сохранить фотографии станции",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }


    private fun removePhoto(path: String) {
        val item = currentItem ?: return
        if (path !in item.photoPaths) return

        val updatedItem = item.copy(
            photoPaths = item.photoPaths.filterNot { it == path }
        )

        scope.launch {
            try {
                viewModel.updateItem(updatedItem)

                currentItem = updatedItem
                onItemUpdated(updatedItem)


                viewModel.deletePhoto(path)

            } catch (_: Exception) {
                Toast.makeText(
                    requireContext(),
                    "Не удалось удалить фотографию",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // ---------------------------------------------------------
    // ПОДГОТОВКА ИЗОБРАЖЕНИЙ ДЛЯ ПЕЧАТИ
    // ---------------------------------------------------------

    private fun loadAttachedPhotoDataUri(path: String): String? {
        val file = File(path)
        if (!file.isFile) return null

        val bounds = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }

        BitmapFactory.decodeFile(file.absolutePath, bounds)

        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        var sampleSize = 1

        while (
            bounds.outWidth / sampleSize > 1600 ||
            bounds.outHeight / sampleSize > 1600
        ) {
            sampleSize *= 2
        }

        val bitmap = BitmapFactory.decodeFile(
            file.absolutePath,
            BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
        ) ?: return null

        var orientedBitmap: Bitmap = bitmap

        try {
            val orientation = runCatching {
                ExifInterface(file.absolutePath).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
            }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)

            val matrix = Matrix()

            when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 ->
                    matrix.postRotate(90f)

                ExifInterface.ORIENTATION_ROTATE_180 ->
                    matrix.postRotate(180f)

                ExifInterface.ORIENTATION_ROTATE_270 ->
                    matrix.postRotate(270f)
            }

            if (!matrix.isIdentity) {
                orientedBitmap = Bitmap.createBitmap(
                    bitmap,
                    0,
                    0,
                    bitmap.width,
                    bitmap.height,
                    matrix,
                    true
                )
            }

            val output = ByteArrayOutputStream()

            orientedBitmap.compress(
                Bitmap.CompressFormat.JPEG,
                84,
                output
            )

            return "data:image/jpeg;base64," +
                    Base64.encodeToString(
                        output.toByteArray(),
                        Base64.NO_WRAP
                    )

        } catch (_: Exception) {
            return null

        } finally {
            if (orientedBitmap !== bitmap) {
                orientedBitmap.recycle()
            }

            bitmap.recycle()
        }
    }

    private fun loadPrintImageLayer(key: String): PrintImageLayer? {
        val context = requireContext()

        val resourceId = context.resources.getIdentifier(
            key,
            "drawable",
            context.packageName
        )
        if (resourceId == 0) return null

        val drawable: Drawable =
            context.resources.getDrawable(resourceId, null)

        val width = drawable.intrinsicWidth
        val height = drawable.intrinsicHeight

        if (width <= 0 || height <= 0) return null

        val bitmap = createBitmap(width, height)

        try {
            val canvas = Canvas(bitmap)

            drawable.setBounds(0, 0, width, height)
            drawable.draw(canvas)

            val output = ByteArrayOutputStream()

            bitmap.compress(
                Bitmap.CompressFormat.PNG,
                100,
                output
            )

            val base64 = Base64.encodeToString(
                output.toByteArray(),
                Base64.NO_WRAP
            )

            return PrintImageLayer(
                key = key,
                dataUri = "data:image/png;base64,$base64",
                width = width,
                height = height
            )

        } finally {
            bitmap.recycle()
        }
    }

    // ---------------------------------------------------------
    // ФОРМИРОВАНИЕ HTML ДОКУМЕНТА
    // ---------------------------------------------------------

    private fun buildStationHtml(item: CartItem): String {
        val rows = mutableListOf<String>()

        rows.add(
            "Барная станция (${item.widthMm} × " +
                    "${item.depthMm} × ${item.heightMm} мм)"
        )

        rows.add(
            "Столешница ${item.widthMm} × ${item.depthMm} мм, " +
                    "сталь ${item.steelType}, " +
                    "толщина ${formatThickness(item.thicknessMm)} мм"
        )

        if (item.pocketsCount > 0) {
            val pocketWidthMm = item.widthMm -
                    if (item.isBlenderShelfAdded) {
                        item.blenderShelfWidthMm
                    } else {
                        0
                    }

            rows.add(
                "Карман для бутылок: ${item.pocketsCount} шт. — " +
                        "ширина $pocketWidthMm мм"
            )
        }

        if (item.isBlenderShelfAdded) {
            rows.add(
                "Полка для блендера — ширина " +
                        "${item.blenderShelfWidthMm} мм"
            )
        }

        if (item.isCustomIceBath) {
            rows.add(
                "Ванна для льда — теплоизолированная " +
                        "(${item.customIceBathWidthMm} × " +
                        "${item.customIceBathDepthMm} × " +
                        "${item.customIceBathHeightMm} мм)"
            )
        } else {
            rows.add(
                "Ванна для льда — теплоизолированная " +
                        "(${item.iceBathWidthMm} × " +
                        "${item.iceBathDepthMm} × " +
                        "${item.iceBathHeightMm} мм)"
            )
        }

        val sinkType = item.solidSinkType

        if (!sinkType.isNullOrBlank() && sinkType != "NONE") {
            val sinkSize = when (sinkType) {
                "SINK_400x400" -> "400 × 400 мм"
                "SINK_400x500" -> "400 × 500 мм"
                "SINK_500x500" -> "500 × 500 мм"
                "SINK_500x400" -> "500 × 400 мм"
                else -> null
            }

            rows.add(
                if (sinkSize != null) {
                    "Цельнотянутая мойка — $sinkSize"
                } else {
                    "Цельнотянутая мойка"
                }
            )
        }

        if (item.isWeldedSinkAdded) {
            rows.add(
                "Сварная мойка — ${item.weldedSinkWidthMm} × " +
                        "${item.weldedSinkDepthMm} × " +
                        "${item.weldedSinkHeightMm} мм"
            )
        }

        val dripTraysForPrint = item.dripTrays.ifEmpty {
            if (
                item.isDripTrayAdded &&
                item.dripTrayWidthMm > 0 &&
                item.dripTrayDepthMm > 0
            ) {
                listOf(
                    com.example.yourbar.budget.domain.calculator.models.DripTraySpec(
                        widthMm = item.dripTrayWidthMm,
                        depthMm = item.dripTrayDepthMm,
                        rinserCount = item.rinserCount
                    )
                )
            } else {
                emptyList()
            }
        }

        dripTraysForPrint.forEachIndexed { index, tray ->

            val rinserText = if (tray.rinserCount > 0) {
                "; ринзеров: ${tray.rinserCount} шт. (Ø120 мм)"
            } else {
                ""
            }

            rows.add(
                "Каплесборник №${index + 1} — " +
                        "${tray.widthMm} × ${tray.depthMm} мм$rinserText"
            )
        }

        if (item.pipeMeters > 0.0) {
            rows.add("Каркас: труба из нержавеющей стали 25 × 25 мм")
        }

        if (item.backBoardCount > 0) {
            rows.add("Борт — ${item.backBoardCount} шт.")
        }

        if (item.faucetHoleCount > 0) {
            rows.add("Отверстие для смесителя: ${item.faucetHoleCount} шт.")
        }

        val imageLayers = StationImageSelector
            .selectImages(item)
            .mapNotNull { key -> loadPrintImageLayer(key) }

        val baseImage = imageLayers.firstOrNull {
            it.key == "station_base"
        }

        val drawingHtml = if (baseImage != null) {

            val layersHtml = imageLayers.joinToString("\n") { layer ->
                """
                <img src="${layer.dataUri}" alt=""
                     style="position:absolute;left:0;top:0;
                            width:100%;height:100%;object-fit:contain;">
                """.trimIndent()
            }

            """
            <div class="drawing"
                 style="aspect-ratio:${baseImage.width}/${baseImage.height};">
                $layersHtml
            </div>
            """.trimIndent()

        } else {
            ""
        }

        val attachedPhotosHtml = item.photoPaths
            .mapIndexedNotNull { index, path ->

                val dataUri = loadAttachedPhotoDataUri(path)
                    ?: return@mapIndexedNotNull null

                """
                <div class="attached-photo">
                    <img src="$dataUri" alt="Фотография ${index + 1}">
                    <div class="photo-caption">
                        Фотография ${index + 1}
                    </div>
                </div>
                """.trimIndent()
            }
            .joinToString("\n")

        val attachedPhotosSection =
            if (attachedPhotosHtml.isNotBlank()) {
                """
                <section class="attached-photos">
                    <h2>Фотографии станции</h2>
                    $attachedPhotosHtml
                </section>
                """.trimIndent()
            } else {
                ""
            }

        fun escapeHtml(text: String): String {
            return text
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
        }

        val rowsHtml = rows.joinToString("\n") {
            "<p>${escapeHtml(it)}</p>"
        }

        return """
            <!DOCTYPE html>
            <html lang="ru">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport"
                      content="width=device-width, initial-scale=1">
                <style>
                    @page {
                        size: A3 portrait;
                        margin: 15mm;
                    }

                    * {
                        box-sizing: border-box;
                    }

                    body {
                        font-family: sans-serif;
                        color: #000;
                        font-size: 16pt;
                        margin: 0;
                    }

                    h1 {
                        font-size: 24pt;
                        margin: 0 0 20px 0;
                    }

                    p {
                        font-size: 16pt;
                        line-height: 1.5;
                        margin: 12px 0;
                    }

                    hr {
                        border: 0;
                        border-top: 2px solid #000;
                    }

                    .attached-photos {
                        margin-top: 18px;
                    }

                    .attached-photos h2 {
                        font-size: 18pt;
                        margin: 16px 0 10px;
                    }

                    .attached-photo {
                        margin: 10px 0 16px;
                        break-inside: avoid;
                        page-break-inside: avoid;
                    }

                    .attached-photo img {
                        display: block;
                        width: 100%;
                        max-height: 150mm;
                        object-fit: contain;
                    }

                    .photo-caption {
                        font-size: 10pt;
                        text-align: center;
                        margin-top: 4px;
                    }

                    .drawing {
                        position: relative;
                        width: 100%;
                        max-width: 100%;
                        margin: 20px auto 0;
                        overflow: hidden;
                        break-inside: avoid;
                        page-break-inside: avoid;
                    }

                    .drawing img {
                        display: block;
                    }
                </style>
            </head>
            <body>
                <h1>Описание барной станции</h1>
                <hr>
                $rowsHtml
                $attachedPhotosSection
                $drawingHtml
            </body>
            </html>
        """.trimIndent()
    }

    // ---------------------------------------------------------
    // ЗАГРУЗКА И ПОДГОТОВКА WEBVIEW
    // ---------------------------------------------------------

    private fun waitForDocumentAssets(
        webView: WebView,
        attemptsLeft: Int = 50,
        onReady: (Int) -> Unit
    ) {
        if (!isAdded || webView !in documentWebViews) return
        webView.evaluateJavascript(
            """
            (function() {
                const images = Array.from(document.images);

                if (!images.every(img => img.complete && img.naturalWidth > 0)) {
                    return -1;
                }

                const doc = document.documentElement;
                const body = document.body;

                return Math.max(
                    doc ? doc.scrollHeight : 0,
                    body ? body.scrollHeight : 0,
                    doc ? doc.offsetHeight : 0,
                    body ? body.offsetHeight : 0
                );
            })();
            """.trimIndent()
        ) { result ->
            if (!isAdded || webView !in documentWebViews) return@evaluateJavascript

            val cssHeight = result
                ?.trim('"')
                ?.toIntOrNull() ?: -1

            if (cssHeight <= 0 && attemptsLeft > 0) {

                webView.postDelayed({
                    waitForDocumentAssets(
                        webView,
                        attemptsLeft - 1,
                        onReady
                    )
                }, 100)

                return@evaluateJavascript
            }

            if (cssHeight <= 0) {
                Toast.makeText(
                    context,
                    "Не удалось загрузить содержимое документа",
                    Toast.LENGTH_LONG
                ).show()

                destroyDocumentWebView(webView)
                return@evaluateJavascript
            }

            val measuredHeight = kotlin.math.ceil(
                cssHeight * webView.scale
            ).toInt()

            onReady(measuredHeight)
        }
    }

    private fun createDocumentWebView(
        item: CartItem,
        onReady: (WebView) -> Unit
    ) {
        val context = this.context

        val decorView = activity.window.decorView as? ViewGroup
            ?: return

        val contentWidth = 1200

        // Невидимый контейнер для формирования документа.
        // Он не должен блокировать клики по основному интерфейсу.
        val host = object : FrameLayout(context) {

            override fun dispatchTouchEvent(
                event: MotionEvent
            ): Boolean {
                return false
            }
        }.apply {
            alpha = 0f
            isClickable = false
            isFocusable = false

            importantForAccessibility =
                View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
        }

        val webView = WebView(context).apply {
            settings.javaScriptEnabled = true
            settings.loadsImagesAutomatically = true
            setBackgroundColor(Color.WHITE)

            setLayerType(View.LAYER_TYPE_SOFTWARE, null)
        }

        documentWebViews.add(webView)
        host.addView(
            webView,
            FrameLayout.LayoutParams(
                contentWidth,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )

        decorView.addView(
            host,
            ViewGroup.LayoutParams(
                contentWidth,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )

        webView.webViewClient = object : WebViewClient() {

            private var handled = false

            override fun onPageFinished(
                view: WebView,
                url: String?
            ) {
                if (handled) return
                handled = true

                view.post {

                    if (currentItem == null || !isAdded) {
                        destroyDocumentWebView(view)
                        return@post
                    }

                    waitForDocumentAssets(view) { measuredHeight ->

                        view.measure(
                            View.MeasureSpec.makeMeasureSpec(
                                contentWidth,
                                View.MeasureSpec.EXACTLY
                            ),
                            View.MeasureSpec.makeMeasureSpec(
                                measuredHeight,
                                View.MeasureSpec.EXACTLY
                            )
                        )

                        view.layout(
                            0,
                            0,
                            contentWidth,
                            measuredHeight
                        )

                        view.scrollTo(0, 0)
                        view.invalidate()

                        view.post {

                            if (currentItem == null || !isAdded) {
                                destroyDocumentWebView(view)
                                return@post
                            }

                            onReady(view)
                        }
                    }
                }
            }
        }

        webView.loadDataWithBaseURL(
            null,
            buildStationHtml(item),
            "text/html",
            "UTF-8",
            null
        )
    }

    // ---------------------------------------------------------
    // УДАЛЕНИЕ ВРЕМЕННОГО WEBVIEW
    // ---------------------------------------------------------

    private fun destroyDocumentWebView(webView: WebView) {
        if (!documentWebViews.remove(webView)) return
        val host = webView.parent as? ViewGroup
        val outerParent = host?.parent as? ViewGroup

        host?.removeView(webView)

        if (host is FrameLayout) {
            outerParent?.removeView(host)
        }

        webView.stopLoading()
        webView.destroy()
    }

    // ---------------------------------------------------------
    // ПЕЧАТЬ
    // ---------------------------------------------------------

    private fun createA3PrintAttributes(): PrintAttributes {
        return PrintAttributes.Builder()
            .setMediaSize(PrintAttributes.MediaSize.ISO_A3)
            .setColorMode(PrintAttributes.COLOR_MODE_COLOR)
            .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
            .build()
    }

    private fun printStationDetails(item: CartItem) {

        createDocumentWebView(item) { webView ->

            val context = this.context

            val printManager = context.getSystemService(
                Context.PRINT_SERVICE
            ) as PrintManager

            try {

                activePrintWebView?.let { previousWebView ->
                    activePrintWebView = null
                    destroyDocumentWebView(previousWebView)
                }

                activePrintWebView = webView

                printManager.print(
                    "Барная станция",
                    webView.createPrintDocumentAdapter(
                        "Описание барной станции"
                    ),
                    createA3PrintAttributes()
                )

            } catch (e: Exception) {

                cleanupPrintWebView(webView)

                Toast.makeText(
                    context,
                    "Ошибка подготовки печати: " +
                            (e.localizedMessage ?: "неизвестная ошибка"),
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun cleanupPrintWebView(
        webView: WebView? = activePrintWebView
    ) {
        if (webView == null) return

        if (activePrintWebView === webView) {
            activePrintWebView = null
        }

        destroyDocumentWebView(webView)
    }

    fun onResume() {

        // После возвращения из системного окна печати
        // удаляем временный WebView.
        cleanupPrintWebView()
    }

    // ---------------------------------------------------------
    // СОЗДАНИЕ И ОТПРАВКА PDF
    // ---------------------------------------------------------

    private fun shareStationPdf(item: CartItem) {

        createDocumentWebView(item) { webView ->

            val context = this.context

            val outputFile = File(
                context.cacheDir,
                "bar_station_${item.id}.pdf"
            )

            val pdfDocument = PdfDocument()
            var renderedBitmap: Bitmap? = null

            try {

                val pageWidth = 842
                val pageHeight = 1191
                val margin = 42

                val contentWidth = pageWidth - margin * 2
                val contentHeight = pageHeight - margin * 2

                require(
                    webView.width > 0 && webView.height > 0
                ) {
                    "Некорректный размер документа"
                }

                val bitmap = Bitmap.createBitmap(
                    webView.width,
                    webView.height,
                    Bitmap.Config.ARGB_8888
                )

                renderedBitmap = bitmap

                val bitmapCanvas = Canvas(bitmap)
                bitmapCanvas.drawColor(Color.WHITE)
                webView.draw(bitmapCanvas)

                val scale = contentWidth.toFloat() / bitmap.width

                val sourcePageHeight = contentHeight / scale

                val pageCount = kotlin.math.ceil(
                    bitmap.height / sourcePageHeight
                ).toInt().coerceAtLeast(1)

                val paint = Paint(
                    Paint.ANTI_ALIAS_FLAG or
                            Paint.FILTER_BITMAP_FLAG
                )

                for (pageIndex in 0 until pageCount) {

                    val pageInfo = PdfDocument.PageInfo.Builder(
                        pageWidth,
                        pageHeight,
                        pageIndex + 1
                    ).create()

                    val page = pdfDocument.startPage(pageInfo)
                    val canvas = page.canvas

                    canvas.drawColor(Color.WHITE)

                    val sourceTop = (
                            pageIndex * sourcePageHeight
                            ).toInt()

                    val sourceBottom = kotlin.math.ceil(
                        (pageIndex + 1) * sourcePageHeight
                    ).toInt().coerceAtMost(bitmap.height)

                    if (sourceBottom > sourceTop) {

                        val sourceRect = Rect(
                            0,
                            sourceTop,
                            bitmap.width,
                            sourceBottom
                        )

                        val destinationHeight = (
                                (sourceBottom - sourceTop) * scale
                                ).toInt()

                        val destinationRect = Rect(
                            margin,
                            margin,
                            pageWidth - margin,
                            margin + destinationHeight
                        )

                        canvas.drawBitmap(
                            bitmap,
                            sourceRect,
                            destinationRect,
                            paint
                        )
                    }

                    pdfDocument.finishPage(page)
                }

                bitmap.recycle()
                renderedBitmap = null

                scope.launch {

                    try {

                        withContext(Dispatchers.IO) {
                            FileOutputStream(outputFile).use { stream ->
                                pdfDocument.writeTo(stream)
                            }
                        }

                        if (!isAdded) return@launch

                        require(
                            outputFile.isFile &&
                                    outputFile.length() > 0
                        ) {
                            "PDF пустой"
                        }

                        val uri = FileProvider.getUriForFile(
                            context,
                            "${context.packageName}.fileprovider",
                            outputFile
                        )

                        val shareIntent = Intent(
                            Intent.ACTION_SEND
                        ).apply {

                            type = "application/pdf"

                            putExtra(
                                Intent.EXTRA_SUBJECT,
                                "Описание барной станции"
                            )

                            putExtra(
                                Intent.EXTRA_STREAM,
                                uri
                            )

                            clipData = ClipData.newUri(
                                context.contentResolver,
                                "Описание барной станции",
                                uri
                            )

                            addFlags(
                                Intent.FLAG_GRANT_READ_URI_PERMISSION
                            )
                        }

                        activity.startActivity(
                            Intent.createChooser(
                                shareIntent,
                                "Поделиться PDF"
                            )
                        )

                    } catch (error: Exception) {

                        if (isAdded) {
                            Toast.makeText(
                                context,
                                "Ошибка формирования PDF: " +
                                        error.localizedMessage,
                                Toast.LENGTH_LONG
                            ).show()
                        }

                    } finally {
                        pdfDocument.close()
                        destroyDocumentWebView(webView)
                    }
                }

            } catch (error: Exception) {

                renderedBitmap?.recycle()
                pdfDocument.close()
                destroyDocumentWebView(webView)

                Toast.makeText(
                    context,
                    "Ошибка создания PDF: ${error.localizedMessage}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // ---------------------------------------------------------
    // ВСПОМОГАТЕЛЬНЫЕ ФУНКЦИИ
    // ---------------------------------------------------------

    private fun formatThickness(value: Double): String {
        return DecimalFormat("0.##").format(value)
    }

    fun close() {
        isAdded = false
        cleanupPrintWebView()
        documentWebViews.toList().forEach(::destroyDocumentWebView)
        currentItem = null
    }
}
