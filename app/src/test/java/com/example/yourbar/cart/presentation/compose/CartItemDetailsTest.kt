package com.example.yourbar.cart.presentation.compose

import com.example.yourbar.budget.domain.calculator.models.DripTraySpec
import com.example.yourbar.cart.domain.CartItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CartItemDetailsTest {
    private val item = CartItem(name = "Бюджет", widthMm = 1500, depthMm = 600,
        heightMm = 850, steelType = "AISI 304", thicknessMm = 1.0, pocketsCount = 2,
        totalWeightKg = 35.6, pipeMeters = 8.5, adjustableLegCount = 4)

    @Test fun userDetailsRemainBrief() {
        assertEquals("Размер: 1500×600×850 мм\nСталь: AISI 304\nТолщина металла: 1.0 мм",
            item.copy(faucetHoleCount = 2, isBlenderShelfAdded = true).cardDetails(false))
    }

    @Test fun adminDetailsIncludeMaterials() {
        val text = item.copy(faucetHoleCount = 2, backBoardCount = 1).cardDetails(true)
        assertEquals(listOf(
            "Сталь: AISI 304  |  Толщина: 1.0 мм  |  Карманов: 2",
            "Труба 25×25: ${"%.1f".format(8.5)} мп",
            "Фанера: ${"%.2f".format(0.9)} м²",
            "Отверстий для смесителя: 2 шт", "Задний борт: 1 шт", "Регулируемые опоры: 4 шт"
        ).joinToString("\n"), text)
    }

    @Test fun multipleTraysTakePriorityOverLegacyFields() {
        val text = item.copy(isDripTrayAdded = true, dripTrayWidthMm = 900, dripTrayDepthMm = 900,
            dripTrays = listOf(DripTraySpec(widthMm = 300, depthMm = 200, rinserCount = 1),
                DripTraySpec(widthMm = 450, depthMm = 250))).cardDetails(true)
        assertTrue(text.contains("Каплесборник №1: 300×200 мм; ринзеров: 1 шт. Ø120 мм"))
        assertTrue(text.contains("Каплесборник №2: 450×250 мм"))
        assertFalse(text.contains("900×900"))
    }

    @Test fun legacyTrayRemainsVisible() {
        val text = item.copy(isDripTrayAdded = true, dripTrayWidthMm = 500, dripTrayDepthMm = 250,
            rinserCount = 2).cardDetails(true)
        assertTrue(text.contains("Каплесборник №1: 500×250 мм; ринзеров: 2 шт. Ø120 мм"))
    }

    @Test fun sinkLabelsRemainUnchanged() {
        for ((type, label) in mapOf("SINK_400x400" to "400×400", "SINK_400x500" to "400×500",
            "SINK_500x500" to "500×500", "SINK_500x400" to "500×400")) {
            assertTrue(item.copy(solidSinkType = type).cardDetails(true)
                .contains("Цельнотянутая мойка: $label мм"))
        }
        assertFalse(item.cardDetails(true).contains("Цельнотянутая мойка"))
    }

    @Test fun weldedSinkConditionIsPreserved() {
        val welded = item.copy(solidSinkType = "SINK_400x400", isWeldedSinkAdded = true,
            weldedSinkWidthMm = 400, weldedSinkDepthMm = 300, weldedSinkHeightMm = 200)
        assertTrue(welded.cardDetails(true).contains("Сварная мойка: 400×300×200 мм"))
        // Preserve the original adapter condition during migration, not a business-rule change.
        assertFalse(welded.copy(solidSinkType = "NONE").cardDetails(true).contains("Сварная мойка"))
    }
}
