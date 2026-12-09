package com.example.yourbar.cart.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.yourbar.cart.domain.CartItem
import com.example.yourbar.cart.domain.mapper.toCartPricing
import com.example.yourbar.cart.domain.mapper.toCartPrices
import com.example.yourbar.cart.domain.model.Prices
import com.example.yourbar.cart.domain.repository.StationPhotoRepository
import com.example.yourbar.cart.domain.usecase.CalculateCartTotalUseCase
import com.example.yourbar.cart.domain.usecase.ClearCartUseCase
import com.example.yourbar.cart.domain.usecase.ObserveCartItemsUseCase
import com.example.yourbar.cart.domain.usecase.RemoveCartItemUseCase
import com.example.yourbar.price.domain.models.BudgetPrices
import com.example.yourbar.price.domain.usecase.ObservePricesUseCase
import com.example.yourbar.workprice.domain.usecase.ObserveLocksmithPricesUseCase
import com.example.yourbar.workprice.domain.usecase.ObserveWeldingPricesUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CartUiState(
    val items: List<CartItem> = emptyList(),
    val totalPrice: Double = 0.0,
    val markupPercent: Double = 0.0,
    val discountPercent: Double = 0.0,
    val prices: Prices = Prices(
        aisi304 = 0.0,
        aisi430 = 0.0,
        pipe25 = 0.0,
        pipe40 = 0.0,
        insulation = 0.0,
        plywood = 0.0,
        adjustableLeg = 0.0,
        sink400x400 = 0.0,
        sink400x500 = 0.0,
        sink500x500 = 0.0,
        sink500x400 = 0.0,
        rinserPerPiece = 0.0
    ),
    val isLoading: Boolean = true
)

private data class CartInputs(
    val items: List<CartItem>,
    val budgetPrices: BudgetPrices,
    val weldingPrices: Map<String, Double>,
    val locksmithPrices: Map<String, Double>
)

class CartViewModel(
    observeCartItems: ObserveCartItemsUseCase,
    observePrices: ObservePricesUseCase,
    observeWeldingPrices: ObserveWeldingPricesUseCase,
    observeLocksmithPrices: ObserveLocksmithPricesUseCase,
    private val calculateCartTotal: CalculateCartTotalUseCase,
    private val removeCartItem: RemoveCartItemUseCase,
    private val clearCartUseCase: ClearCartUseCase,
    private val stationPhotoRepository: StationPhotoRepository
) : ViewModel() {

    private val markupPercent = MutableStateFlow(0.0)
    private val discountPercent = MutableStateFlow(0.0)

    private val inputs = combine(
        observeCartItems(),
        observePrices(),
        observeWeldingPrices(),
        observeLocksmithPrices()
    ) { items, budgetPrices, welding, locksmith ->
        CartInputs(
            items = items,
            budgetPrices = budgetPrices ?: BudgetPrices(),
            weldingPrices = welding.associate { it.title to it.price.toDouble() },
            locksmithPrices = locksmith.associate { it.title to it.price.toDouble() }
        )
    }

    val uiState: StateFlow<CartUiState> = combine(
        inputs,
        markupPercent,
        discountPercent
    ) { data, markup, discount ->
        val prices = data.budgetPrices.toCartPrices()
        val pricing = prices.toCartPricing(
            weldingPrices = data.weldingPrices,
            locksmithPrices = data.locksmithPrices
        )
        CartUiState(
            items = data.items,
            totalPrice = calculateCartTotal(
                items = data.items,
                pricing = pricing,
                markupPercent = markup,
                discountPercent = discount
            ),
            markupPercent = markup,
            discountPercent = discount,
            prices = prices,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CartUiState()
    )

    fun setMarkupPercent(value: Double) {
        markupPercent.value = value
    }

    fun setDiscountPercent(value: Double) {
        discountPercent.value = value
    }

    fun removeItem(id: String) {
        viewModelScope.launch {
            removeCartItem(id)
            stationPhotoRepository.deleteStation(id)
        }
    }

    fun clearCart() {
        viewModelScope.launch {
            val stationIds = uiState.value.items.map { it.id }
            clearCartUseCase()
            stationIds.forEach { id -> stationPhotoRepository.deleteStation(id) }
        }
    }

    fun getSinkPrice(item: CartItem): Double {
        val prices = uiState.value.prices
        return when (item.solidSinkType) {
            "SINK_400x400" -> prices.sink400x400
            "SINK_400x500" -> prices.sink400x500
            "SINK_500x500" -> prices.sink500x500
            "SINK_500x400" -> prices.sink500x400
            null -> 0.0
            else -> 0.0
        }
    }
}
