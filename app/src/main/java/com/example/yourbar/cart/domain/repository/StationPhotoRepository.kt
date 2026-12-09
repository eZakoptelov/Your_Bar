package com.example.yourbar.cart.domain.repository

interface StationPhotoRepository {
    suspend fun copyFromUri(stationId: String, uri: String): String
    suspend fun deletePhoto(path: String)
    suspend fun deleteStation(stationId: String)
}
