package com.example.yourbar.cart.domain.mapper

import com.example.yourbar.cart.domain.model.Prices
import com.example.yourbar.price.domain.models.BudgetPrices

fun BudgetPrices.toCartPrices(): Prices {
    return Prices(
        aisi304 = aisi304PerKg,
        aisi430 = aisi430PerKg,
        pipe25 = pipe25PerM,
        pipe40 = pipe40PerM,
        insulation = insulationPerM2,
        plywood = plywoodPerM2,
        adjustableLeg = adjustableLegPerPiece,
        sink400x400 = sink400x400PerPiece,
        sink400x500 = sink400x500PerPiece,
        sink500x500 = sink500x500PerPiece,
        sink500x400 = sink500x400PerPiece,
        rinserPerPiece = rinserPerPiece
    )
}