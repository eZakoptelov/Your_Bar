package com.example.yourbar.cart.domain.usecase

import com.example.yourbar.cart.domain.CartItem
import com.example.yourbar.cart.domain.repository.CartRepository
import kotlinx.coroutines.flow.Flow

class ObserveCartItemsUseCase(private val repository: CartRepository) {
    operator fun invoke(): Flow<List<CartItem>> = repository.items
}
