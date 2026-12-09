package com.example.yourbar.workprice.domain.usecase

import com.example.yourbar.workprice.domain.repository.WorkPriceRepository

class SeedWorkPricesUseCase(private val repository: WorkPriceRepository) {
    suspend operator fun invoke() = repository.seedIfEmpty()
}
