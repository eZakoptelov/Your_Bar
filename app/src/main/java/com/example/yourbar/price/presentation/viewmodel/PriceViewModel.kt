package com.example.yourbar.price.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.yourbar.price.domain.models.BudgetPrices
import com.example.yourbar.price.domain.usecase.LoadPricesUseCase
import com.example.yourbar.price.domain.usecase.SavePricesUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class PriceViewModel(
    loadPricesUseCase: LoadPricesUseCase,
    private val savePricesUseCase: SavePricesUseCase
) : ViewModel() {

    private val _prices = MutableStateFlow(loadPricesUseCase())
    val prices: StateFlow<BudgetPrices> = _prices.asStateFlow()

    private val saveMutex = Mutex()

    fun save(prices: BudgetPrices) {
        if (_prices.value == prices) return
        _prices.value = prices
        viewModelScope.launch {
            saveMutex.withLock { savePricesUseCase(prices) }
        }
    }
}
