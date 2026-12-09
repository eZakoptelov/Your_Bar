package com.example.yourbar.cart.domain.usecase

import com.example.yourbar.cart.domain.repository.CartRepository

class RemoveCartItemUseCase(private val repository: CartRepository) {
    suspend operator fun invoke(id: String) = repository.remove(id)
}
