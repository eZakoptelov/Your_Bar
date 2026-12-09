package com.example.yourbar.price.domain.usecase

import com.example.yourbar.price.domain.models.BudgetPrices
import com.example.yourbar.price.domain.repository.PriceRepository

class LoadPricesUseCase(private val repository: PriceRepository) {
    operator fun invoke(): BudgetPrices = repository.load()
}
