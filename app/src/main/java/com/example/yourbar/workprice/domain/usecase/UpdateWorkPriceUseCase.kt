package com.example.yourbar.workprice.domain.usecase

import com.example.yourbar.workprice.domain.WorkPriceItem
import com.example.yourbar.workprice.domain.repository.WorkPriceRepository

class UpdateWorkPriceUseCase(private val repository: WorkPriceRepository) {
    suspend operator fun invoke(item: WorkPriceItem) = repository.updatePrice(item)
}
