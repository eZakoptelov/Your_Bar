package com.example.yourbar.cart.data.storage

import android.content.Context
import android.net.Uri
import com.example.yourbar.cart.domain.repository.StationPhotoRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class StationPhotoRepositoryImpl(context: Context) : StationPhotoRepository {
    private val appContext = context.applicationContext

    override suspend fun copyFromUri(stationId: String, uri: String): String =
        withContext(Dispatchers.IO) {
            StationPhotoStorage.copyFromUri(
                appContext,
                stationId,
                Uri.parse(uri)
            )
        }

    override suspend fun deletePhoto(path: String) {
        withContext(Dispatchers.IO) {
            StationPhotoStorage.deletePhoto(path)
        }
    }

    override suspend fun deleteStation(stationId: String) {
        withContext(Dispatchers.IO) {
            StationPhotoStorage.deleteStation(appContext, stationId)
        }
    }
}
