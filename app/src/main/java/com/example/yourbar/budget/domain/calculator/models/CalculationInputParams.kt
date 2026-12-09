package com.example.yourbar.budget.domain.calculator.models

data class CalculationInputParams(
    val widthMm: Int,
    val depthMm: Int,
    val steelType: SteelType,
    val thicknessMm: Double,
    val pocketCount: Int = 0,
    val pocketHeightMm: Int = 260,
    val isShelfAdded: Boolean = false,
    val blenderShelfWidthMm: Int = 0,
    val faucetHoleCount: Int = 0,
    val backBoardCount: Int = 0,
    val isAdmin: Boolean = false,
    val adjustableLegCount: Int = 0,
    val solidSinkType: SolidSinkType = SolidSinkType.NONE,
    val isCustomIceBath: Boolean = false,
    val customIceBathWidthMm: Int = 0,
    val customIceBathDepthMm: Int = 0,
    val customIceBathHeightMm: Int = 90,
    val isWeldedSinkAdded: Boolean = false,
    val weldedSinkWidthMm: Int = 0,
    val weldedSinkDepthMm: Int = 0,
    val weldedSinkHeightMm: Int = 0,
    val dripTrays: List<DripTraySpec> = emptyList()
)
