package com.example.yourbar.cart.domain.usecase

import com.example.yourbar.cart.domain.repository.CartRepository

class ClearCartUseCase(private val repository: CartRepository) {
    suspend operator fun invoke() = repository.clear()
}
