package com.example.yourbar.workprice.domain.usecase

import com.example.yourbar.workprice.domain.WorkPriceItem
import com.example.yourbar.workprice.domain.repository.WorkPriceRepository
import kotlinx.coroutines.flow.Flow

class ObserveWeldingPricesUseCase(private val repository: WorkPriceRepository) {
    operator fun invoke(): Flow<List<WorkPriceItem>> = repository.observeWelding()
}
