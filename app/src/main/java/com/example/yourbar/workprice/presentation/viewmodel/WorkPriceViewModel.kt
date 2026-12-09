package com.example.yourbar.workprice.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.yourbar.workprice.domain.WorkPriceItem
import com.example.yourbar.workprice.domain.usecase.ObserveLocksmithPricesUseCase
import com.example.yourbar.workprice.domain.usecase.ObserveWeldingPricesUseCase
import com.example.yourbar.workprice.domain.usecase.SeedWorkPricesUseCase
import com.example.yourbar.workprice.domain.usecase.UpdateWorkPriceUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class WorkPriceViewModel(
    observeWeldingPrices: ObserveWeldingPricesUseCase,
    observeLocksmithPrices: ObserveLocksmithPricesUseCase,
    private val seedWorkPrices: SeedWorkPricesUseCase,
    private val updateWorkPrice: UpdateWorkPriceUseCase
) : ViewModel() {

    val weldingPrices: Flow<List<WorkPriceItem>> = observeWeldingPrices()
    val locksmithPrices: Flow<List<WorkPriceItem>> = observeLocksmithPrices()

    init {
        viewModelScope.launch {
            seedWorkPrices()
        }
    }

    private val updateMutex = Mutex()

    fun updatePrice(item: WorkPriceItem) {
        viewModelScope.launch {
            updateMutex.withLock { updateWorkPrice(item) }
        }
    }
}
