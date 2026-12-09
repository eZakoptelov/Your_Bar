package com.example.yourbar.cart.domain.usecase

import com.example.yourbar.cart.domain.CartItem
import com.example.yourbar.cart.domain.repository.CartRepository

class UpdateCartItemUseCase(private val repository: CartRepository) {
    suspend operator fun invoke(item: CartItem) = repository.update(item)
}
