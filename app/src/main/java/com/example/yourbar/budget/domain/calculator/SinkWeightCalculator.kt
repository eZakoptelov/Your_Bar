package com.example.yourbar.budget.domain.calculator

import com.example.yourbar.utils.Constants

/**
 * Единый расчёт веса сварной ёмкости из AISI 304.
 * Используется и для ванны для льда, и для сварной мойки.
 * Входные размеры — готовые размеры, введённые пользователем.
 * Технологические припуски +30/+15 мм учитываются в размерах заготовок.
 */
object SinkWeightCalculator {

    data class CutDimensions(
        val overallWidthMm: Int,
        val overallDepthMm: Int,
        val frontBackWidthMm: Int,
        val frontBackHeightMm: Int,
        val bottomWidthMm: Int,
        val bottomDepthMm: Int,
        val sideWidthMm: Int,
        val sideHeightMm: Int
    )

    fun cutDimensions(widthMm: Int, depthMm: Int, heightMm: Int): CutDimensions {
        return CutDimensions(
            overallWidthMm = widthMm + 30,
            overallDepthMm = depthMm + 30,
            frontBackWidthMm = widthMm + 30,
            frontBackHeightMm = heightMm + 15,
            bottomWidthMm = widthMm + 30,
            bottomDepthMm = depthMm,
            sideWidthMm = depthMm + 30,
            sideHeightMm = heightMm + 30
        )
    }

    /** Формула сохранена без изменения: перед/зад + дно + две боковые стенки. */
    fun calculateWeightKg(
        widthMm: Int,
        depthMm: Int,
        heightMm: Int
    ): Double {
        require(widthMm > 0 && depthMm > 0 && heightMm > 0) {
            "Размеры ёмкости должны быть больше нуля"
        }
        val cuts = cutDimensions(widthMm, depthMm, heightMm)

        val frontBackArea =
            2 * (cuts.frontBackWidthMm / 1000.0) *
                    (cuts.frontBackHeightMm / 1000.0)

        val bottomArea =
            (cuts.bottomWidthMm / 1000.0) *
                    (cuts.bottomDepthMm / 1000.0)

        val sideArea =
            2 * (cuts.sideWidthMm / 1000.0) *
                    (cuts.sideHeightMm / 1000.0)

        val volume = (frontBackArea + bottomArea + sideArea) * (1.0 / 1000.0)
        return volume * Constants.DENSITY_AISI_304
    }

    /** Подробная раскладка заготовок для администратора. */
    fun formatAdminDimensions(
        widthMm: Int,
        depthMm: Int,
        heightMm: Int
    ): String {
        val cuts = cutDimensions(widthMm, depthMm, heightMm)
        return "Размеры для расчёта веса: ${cuts.overallWidthMm}×" +
                "${cuts.overallDepthMm}×${heightMm} мм\n" +
                "Передняя и задняя стенки: ${cuts.frontBackWidthMm}×" +
                "${cuts.frontBackHeightMm} мм (2 шт.)\n" +
                "Дно: ${cuts.bottomWidthMm}×${cuts.bottomDepthMm} мм (1 шт.)\n" +
                "Боковые стенки: ${cuts.sideWidthMm}×" +
                "${cuts.sideHeightMm} мм (2 шт.)"
    }
}
