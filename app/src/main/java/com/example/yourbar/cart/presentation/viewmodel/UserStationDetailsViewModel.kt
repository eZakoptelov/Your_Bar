package com.example.yourbar.cart.presentation.viewmodel

import androidx.lifecycle.ViewModel
import com.example.yourbar.cart.domain.CartItem
import com.example.yourbar.cart.domain.repository.StationPhotoRepository
import com.example.yourbar.cart.domain.usecase.UpdateCartItemUseCase

class UserStationDetailsViewModel(
    private val updateCartItem: UpdateCartItemUseCase,
    private val stationPhotoRepository: StationPhotoRepository
) : ViewModel() {

    suspend fun updateItem(item: CartItem) {
        updateCartItem(item)
    }

    suspend fun copyPhoto(stationId: String, uri: String): String =
        stationPhotoRepository.copyFromUri(stationId, uri)

    suspend fun deletePhoto(path: String) {
        stationPhotoRepository.deletePhoto(path)
    }
}
