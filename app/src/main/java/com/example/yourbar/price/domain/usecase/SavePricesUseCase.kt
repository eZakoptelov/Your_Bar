package com.example.yourbar.price.domain.usecase

import com.example.yourbar.price.domain.models.BudgetPrices
import com.example.yourbar.price.domain.repository.PriceRepository

class SavePricesUseCase(private val repository: PriceRepository) {
    suspend operator fun invoke(prices: BudgetPrices) = repository.save(prices)
}
