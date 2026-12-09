package com.example.yourbar.price.domain.usecase

import com.example.yourbar.price.domain.models.BudgetPrices
import com.example.yourbar.price.domain.repository.PriceRepository
import kotlinx.coroutines.flow.Flow

class ObservePricesUseCase(private val repository: PriceRepository) {
    operator fun invoke(): Flow<BudgetPrices?> = repository.observe()
}
