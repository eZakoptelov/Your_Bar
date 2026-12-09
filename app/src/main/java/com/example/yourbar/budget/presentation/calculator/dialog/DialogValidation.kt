package com.example.yourbar.budget.presentation.calculator.dialog

import com.example.yourbar.budget.domain.calculator.models.SolidSinkType

/** Same conditions and warning strings as the original SinkBottomSheet. */
internal fun solidSinkWarning(type: SolidSinkType, stationWidthMm: Int, stationDepthMm: Int): String? {
    if (type == SolidSinkType.NONE) return null
    if (type.depthMm + 100 > stationDepthMm) {
        return "Мойка ${type.label} не влезет по глубине (нужно ${type.depthMm + 100} мм, станция $stationDepthMm мм)"
    }
    if (type.widthMm + 150 >= stationWidthMm) {
        return "Мойка ${type.label} не влезет по ширине (нужно ${type.widthMm + 120} мм, станция $stationWidthMm мм)"
    }
    return null
}
