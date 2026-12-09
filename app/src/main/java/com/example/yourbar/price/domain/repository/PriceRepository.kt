package com.example.yourbar.price.domain.repository

import com.example.yourbar.price.domain.models.BudgetPrices
import kotlinx.coroutines.flow.Flow

interface PriceRepository {
    fun observe(): Flow<BudgetPrices?>
    fun load(): BudgetPrices
    suspend fun save(prices: BudgetPrices)
}
