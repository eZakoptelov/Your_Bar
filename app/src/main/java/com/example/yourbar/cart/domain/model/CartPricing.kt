
package com.example.yourbar.cart.domain.model

data class CartPricing(
    val aisi304: Double,
    val aisi430: Double,
    val pipe25: Double,
    val pipe40: Double,
    val insulation: Double,
    val plywood: Double,
    val adjustableLeg: Double,
    val sink400x400: Double,
    val sink400x500: Double,
    val sink500x500: Double,
    val sink500x400: Double,
    val rinserPerPiece: Double,
    val weldingPrices: Map<String, Double>,
    val locksmithPrices: Map<String, Double>
)
