
package com.example.yourbar.cart.domain.repository

import com.example.yourbar.cart.domain.CartItem
import kotlinx.coroutines.flow.Flow

interface CartRepository {

    val items: Flow<List<CartItem>>

    suspend fun add(item: CartItem)

    suspend fun remove(id: String)

    suspend fun clear()

    suspend fun itemCount(): Int

    suspend fun update(item: CartItem)
}
