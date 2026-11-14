package com.example.yourbar.budget.presentation.calculator.model

import com.example.yourbar.budget.domain.calculator.models.SolidSinkType

data class StationConfig(
    var pocketCount: Int = 0,
    var pocketHeightChoice: Int = 0,
    var blenderShelfWidthMm: Int = 0,
    var solidSinkType: SolidSinkType = SolidSinkType.NONE,
    var isCustomIceBath: Boolean = false,
    var customIceBathWidthMm: Int = 0,
    var customIceBathDepthMm: Int = 0,
    var customIceBathHeightMm: Int = 0,
    var isWeldedSinkAdded: Boolean = false,
    var weldedSinkWidthMm: Int = 0,
    var weldedSinkDepthMm: Int = 0,
    var weldedSinkHeightMm: Int = 0,
    var isDripTrayAdded: Boolean = false,
    var dripTrayWidthMm: Int = 0,
    var dripTrayDepthMm: Int = 0,
    var rinserCount: Int = 0
) {
    val pocketHeightMm: Int get() = if (pocketHeightChoice == 0) 260 else 210
    val isShelfAdded: Boolean get() = blenderShelfWidthMm > 0
}
