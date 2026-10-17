
package com.example.yourbar.cart.data.repository

import com.example.yourbar.cart.data.dao.CartDao
import com.example.yourbar.cart.data.mapper.toDomain
import com.example.yourbar.cart.data.mapper.toEntity
import com.example.yourbar.cart.domain.CartItem
import com.example.yourbar.cart.domain.repository.CartRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CartRepositoryImpl(
    private val dao: CartDao
) : CartRepository {

    override val items: Flow<List<CartItem>> =
        dao.observeAll().map { entities ->
            entities.map { it.toDomain() }
        }

    override suspend fun add(item: CartItem) {
        dao.insert(item.toEntity())
    }

    override suspend fun remove(id: String) {
        dao.remove(id)
    }

    override suspend fun clear() {
        dao.clear()
    }

    override suspend fun itemCount(): Int {
        return dao.count()
    }

    override suspend fun update(item: CartItem) {
        dao.update(item.toEntity())
    }
}
