package com.example.yourbar.workprice.domain.repository

import com.example.yourbar.workprice.domain.WorkPriceItem
import kotlinx.coroutines.flow.Flow

interface WorkPriceRepository {
    fun observeWelding(): Flow<List<WorkPriceItem>>
    fun observeLocksmith(): Flow<List<WorkPriceItem>>
    suspend fun seedIfEmpty()
    suspend fun updatePrice(item: WorkPriceItem)
}
