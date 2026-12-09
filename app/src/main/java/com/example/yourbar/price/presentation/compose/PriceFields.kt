package com.example.yourbar.price.presentation.compose

import com.example.yourbar.price.domain.models.BudgetPrices
import java.text.DecimalFormat

internal fun BudgetPrices.toPriceFields(): List<String> = listOf(
    aisi304PerKg,
    aisi430PerKg,
    pipe25PerM,
    pipe40PerM,
    insulationPerM2,
    plywoodPerM2,
    adjustableLegPerPiece,
    sink400x400PerPiece,
    sink400x500PerPiece,
    sink500x500PerPiece,
    sink500x400PerPiece,
    rinserPerPiece
).map { if (it <= 0.0) "" else DecimalFormat("0.##").format(it) }

internal fun List<String>.toBudgetPrices(): BudgetPrices = BudgetPrices(
    aisi304PerKg = priceAt(0),
    aisi430PerKg = priceAt(1),
    pipe25PerM = priceAt(2),
    pipe40PerM = priceAt(3),
    insulationPerM2 = priceAt(4),
    plywoodPerM2 = priceAt(5),
    adjustableLegPerPiece = priceAt(6),
    sink400x400PerPiece = priceAt(7),
    sink400x500PerPiece = priceAt(8),
    sink500x500PerPiece = priceAt(9),
    sink500x400PerPiece = priceAt(10),
    rinserPerPiece = priceAt(11)
)

private fun List<String>.priceAt(index: Int): Double =
    get(index).replace(',', '.').toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0.0 } ?: 0.0
