package com.example.yourbar.cart.domain.usecase

import com.example.yourbar.cart.domain.CartItem
import com.example.yourbar.cart.domain.calculator.CartPriceCalculator
import com.example.yourbar.cart.domain.model.CartPricing

class CalculateCartTotalUseCase(
    private val calculator: CartPriceCalculator
) {

    operator fun invoke(
        items: List<CartItem>,
        pricing: CartPricing,
        markupPercent: Double,
        discountPercent: Double = 0.0
    ): Double {
        return calculator.calculateTotal(
            items = items,
            pricing = pricing,
            markupPercent = markupPercent,
            discountPercent = discountPercent
        )
    }

}