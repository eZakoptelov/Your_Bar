package com.example.yourbar.budget.domain.calculator.models

data class CalculationResult(
    val totalWeightKg: Double,
    val countertopWeightKg: Double,
    val pocketWeightKg: Double,
    val additionalPocketsTotalWeightKg: Double,
    val sinkWeightKg: Double,
    val insertWeightKg: Double,
    val partitionsWeightKg: Double,
    val weightAisi304Kg: Double,
    val weightAisi430Kg: Double,
    val blenderShelfWeightKg: Double = 0.0,
    val insulationAreaSqM: Double = 0.0,
    val faucetHoleCount: Int = 0,
    val backBoardCount: Int = 0,
    val adjustableLegCount: Int = 0,
    val pocketHeightMm: Int = 260,
    val solidSinkType: SolidSinkType = SolidSinkType.NONE,
    val iceBathWidthMm: Int = 0,
    val iceBathDepthMm: Int = 0,
    val iceBathHeightMm: Int = 0,
    val weldedSinkWeightKg: Double = 0.0,
    val weldedSinkWidthMm: Int = 0,
    val weldedSinkDepthMm: Int = 0,
    val weldedSinkHeightMm: Int = 0,
    val dripTrayBodyWeightKg: Double = 0.0,
    val dripTraySurfaceWeightKg: Double = 0.0,
    val dripTrayWeights: List<DripTrayWeight> = emptyList()
)

data class DripTrayWeight(
    val bodyWeightKg: Double,
    val surfaceWeightKg: Double
)
