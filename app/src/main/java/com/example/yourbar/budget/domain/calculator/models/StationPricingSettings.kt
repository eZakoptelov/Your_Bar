package com.example.yourbar.budget.domain.calculator.models

data class StationPricingSettings(
    val adjustableLegPricePerUnit: Double = 0.0,
    val sink400x400Price: Double = 0.0,
    val sink400x500Price: Double = 0.0,
    val sink500x500Price: Double = 0.0,
    val sink500x400Price: Double = 0.0
)
