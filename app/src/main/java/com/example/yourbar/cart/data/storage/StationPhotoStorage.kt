package com.example.yourbar.cart.data.storage

import android.content.Context
import android.net.Uri
import android.webkit.MimeTypeMap
import java.io.File
import java.io.IOException
import java.util.UUID
import com.example.yourbar.cart.domain.model.StationPhotoLimits
object StationPhotoStorage {

    const val MAX_PHOTOS_PER_STATION = StationPhotoLimits.MAX_PHOTOS_PER_STATION

    fun copyFromUri(
        context: Context,
        stationId: String,
        uri: Uri
    ): String {
        val resolver = context.contentResolver
        val mimeType = resolver.getType(uri)?.lowercase()
            ?: throw IOException("Не удалось определить формат изображения")

        if (!mimeType.startsWith("image/")) {
            throw IOException("Можно прикреплять только изображения")
        }

        val extension = when (mimeType) {
            "image/jpeg", "image/jpg" -> "jpg"
            "image/png" -> "png"
            "image/webp" -> "webp"
            "image/heic" -> "heic"
            "image/heif" -> "heif"
            else -> MimeTypeMap.getSingleton()
                .getExtensionFromMimeType(mimeType)
                ?.lowercase()
                ?.takeIf { it.matches(Regex("[a-z0-9]{2,5}")) }
                ?: "img"
        }

        val stationDirectory = File(
            context.filesDir,
            "station_photos/$stationId"
        )

        if (!stationDirectory.exists() && !stationDirectory.mkdirs()) {
            throw IOException("Не удалось создать папку фотографий станции")
        }

        val destination = File(
            stationDirectory,
            "${UUID.randomUUID()}.$extension"
        )

        try {
            val input = resolver.openInputStream(uri)
                ?: throw IOException("Не удалось открыть выбранное изображение")

            input.use { source ->
                destination.outputStream().use { target ->
                    source.copyTo(target)
                }
            }
        } catch (error: Exception) {
            destination.delete()
            throw error
        }

        return destination.absolutePath
    }

    fun deletePhoto(path: String) {
        val file = File(path)
        file.delete()
        file.parentFile?.let { directory ->
            if (directory.isDirectory && directory.list().isNullOrEmpty()) {
                directory.delete()
            }
        }
    }

    fun deleteStation(context: Context, stationId: String) {
        File(context.filesDir, "station_photos/$stationId").deleteRecursively()
    }
}
