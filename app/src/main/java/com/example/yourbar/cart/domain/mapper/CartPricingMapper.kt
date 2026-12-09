package com.example.yourbar.cart.domain.mapper

import com.example.yourbar.cart.domain.model.CartPricing
import com.example.yourbar.cart.domain.model.Prices

fun Prices.toCartPricing(
    weldingPrices: Map<String, Double>,
    locksmithPrices: Map<String, Double>
): CartPricing {
    return CartPricing(
        aisi304 = aisi304,
        aisi430 = aisi430,
        pipe25 = pipe25,
        pipe40 = pipe40,
        insulation = insulation,
        plywood = plywood,
        adjustableLeg = adjustableLeg,
        sink400x400 = sink400x400,
        sink400x500 = sink400x500,
        sink500x500 = sink500x500,
        sink500x400 = sink500x400,
        rinserPerPiece = rinserPerPiece,
        weldingPrices = weldingPrices,
        locksmithPrices = locksmithPrices
    )
}