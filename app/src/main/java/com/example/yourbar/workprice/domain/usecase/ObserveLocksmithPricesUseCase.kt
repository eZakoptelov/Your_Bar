package com.example.yourbar.workprice.domain.usecase

import com.example.yourbar.workprice.domain.WorkPriceItem
import com.example.yourbar.workprice.domain.repository.WorkPriceRepository
import kotlinx.coroutines.flow.Flow

class ObserveLocksmithPricesUseCase(private val repository: WorkPriceRepository) {
    operator fun invoke(): Flow<List<WorkPriceItem>> = repository.observeLocksmith()
}
