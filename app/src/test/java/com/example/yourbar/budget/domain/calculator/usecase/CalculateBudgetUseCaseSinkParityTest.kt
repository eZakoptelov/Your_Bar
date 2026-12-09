package com.example.yourbar.budget.domain.calculator.usecase

import com.example.yourbar.budget.domain.calculator.SinkWeightCalculator
import com.example.yourbar.budget.domain.calculator.models.CalculationInputParams
import com.example.yourbar.budget.domain.calculator.models.SolidSinkType
import com.example.yourbar.budget.domain.calculator.models.SteelType
import com.example.yourbar.budget.domain.calculator.models.StationPartsBuilder
import org.junit.Assert.assertEquals
import org.junit.Test

class CalculateBudgetUseCaseSinkParityTest {

    @Test
    fun iceBathAndWeldedSinkUseTheSameCalculationForIdenticalDimensions() {
        val baseParams = CalculationInputParams(
            widthMm = 1500,
            depthMm = 700,
            steelType = SteelType.AISI_304,
            thicknessMm = 1.0,
            solidSinkType = SolidSinkType.NONE,
            isCustomIceBath = true,
            customIceBathWidthMm = 500,
            customIceBathDepthMm = 400,
            customIceBathHeightMm = 250,
            isWeldedSinkAdded = true,
            weldedSinkWidthMm = 500,
            weldedSinkDepthMm = 400,
            weldedSinkHeightMm = 250
        )

        listOf(false, true).forEach { isAdmin ->
            val result = CalculateBudgetUseCase().execute(
                baseParams.copy(isAdmin = isAdmin)
            )

            assertEquals(
                "Ванна для льда и сварная мойка должны иметь одинаковый вес " +
                        "при одинаковых готовых размерах (isAdmin=$isAdmin)",
                result.sinkWeightKg,
                result.weldedSinkWeightKg,
                1e-9
            )
        }
    }

    @Test
    fun adminCutListAddsTechnologicalAllowancesButKeepsEnteredDimensionsAsInput() {
        val description = SinkWeightCalculator.formatAdminDimensions(
            widthMm = 500,
            depthMm = 400,
            heightMm = 250
        )

        assertEquals(
            "Размеры для расчёта веса: 530×430×250 мм\n" +
                    "Передняя и задняя стенки: 530×265 мм (2 шт.)\n" +
                    "Дно: 530×400 мм (1 шт.)\n" +
                    "Боковые стенки: 430×280 мм (2 шт.)",
            description
        )
    }
    @Test
    fun adminGetsTheSamePlusThirtyCutListForIceBathAndWeldedSinkWhileUserGetsEnteredSizes() {
        val params = CalculationInputParams(
            widthMm = 1500,
            depthMm = 700,
            steelType = SteelType.AISI_304,
            thicknessMm = 1.0,
            solidSinkType = SolidSinkType.NONE,
            isCustomIceBath = true,
            customIceBathWidthMm = 500,
            customIceBathDepthMm = 400,
            customIceBathHeightMm = 250,
            isWeldedSinkAdded = true,
            weldedSinkWidthMm = 500,
            weldedSinkDepthMm = 400,
            weldedSinkHeightMm = 250
        )
        val result = CalculateBudgetUseCase().execute(params)

        val adminParts = StationPartsBuilder.build(params, result, isAdmin = true)
        val adminBath = adminParts.first { it.title == "Ванна для льда" }.dimensions
        val adminWelded = adminParts.first { it.title == "Сварная мойка" }.dimensions
        assertEquals(adminBath, adminWelded)
        assertEquals(
            "Размеры для расчёта веса: 530×430×250 мм\n" +
                    "Передняя и задняя стенки: 530×265 мм (2 шт.)\n" +
                    "Дно: 530×400 мм (1 шт.)\n" +
                    "Боковые стенки: 430×280 мм (2 шт.)",
            adminWelded
        )

        val userParts = StationPartsBuilder.build(params, result, isAdmin = false)
        val userBath = userParts.first { it.title == "Ванна для льда" }.dimensions
        val userWelded = userParts.first { it.title == "Сварная мойка" }.dimensions
        assertEquals("500×400×250 мм", userBath)
        assertEquals(userBath, userWelded)
    }

}
