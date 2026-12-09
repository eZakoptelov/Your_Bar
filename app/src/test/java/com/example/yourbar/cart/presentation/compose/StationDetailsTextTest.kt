package com.example.yourbar.cart.presentation.compose

import com.example.yourbar.budget.domain.calculator.models.DripTraySpec
import com.example.yourbar.budget.domain.calculator.models.StationPart
import com.example.yourbar.budget.presentation.compose.presentationText
import com.example.yourbar.cart.domain.CartItem
import org.junit.Test
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertNull

class StationDetailsTextTest {
    private val item = CartItem(name = "Budget", widthMm = 1200, depthMm = 650,
        heightMm = 900, steelType = "AISI 304", thicknessMm = 1.2, pocketsCount = 0,
        totalWeightKg = 34.0, pipeMeters = 0.0, iceBathWidthMm = 400,
        iceBathDepthMm = 500, iceBathHeightMm = 300)

    @Test fun basicDescription() {
        val rows = stationDescription(item)
        assertEquals(3, rows.size)
        assertEquals("Барная станция (1200 × 650 × 900 мм)", rows.first())
        assertEquals("Ванна для льда — теплоизолированная (400 × 500 × 300 мм)", rows.last())
    }
    @Test fun pocketWidthWithShelf() {
        val rows = stationDescription(item.copy(pocketsCount = 2, isBlenderShelfAdded = true, blenderShelfWidthMm = 300))
        assertTrue("Карман для бутылок: 2 шт. — ширина 900 мм" in rows)
        assertTrue("Полка для блендера — ширина 300 мм" in rows)
    }
    @Test fun multipleTrays() {
        val rows = stationDescription(item.copy(dripTrays = listOf(DripTraySpec(widthMm = 300, depthMm = 150, rinserCount = 2),
            DripTraySpec(widthMm = 250, depthMm = 100))))
        assertTrue("Каплесборник №1 — 300 × 150 мм; ринзеров: 2 шт. (Ø120 мм)" in rows)
        assertTrue("Каплесборник №2 — 250 × 100 мм" in rows)
    }
    @Test fun legacyTray() {
        assertTrue("Каплесборник №1 — 200 × 100 мм" in stationDescription(item.copy(
            isDripTrayAdded = true, dripTrayWidthMm = 200, dripTrayDepthMm = 100)))
    }
    @Test fun regularPart() {
        val part = StationPart("Столешница", "1200×650 мм", "AISI 304", 1.2, 8.4).presentationText()
        assertEquals("Размеры: 1200×650 мм", part.dimensions)
        assertEquals("Сталь: AISI 304, толщина 1.2 мм", part.material)
        assertEquals("Количество: 1 шт", part.quantity)
        assertEquals("Вес: ${"%.2f".format(8.4)} кг", part.weight)
    }
    @Test fun pipePart() {
        val part = StationPart("Профильная нержавеющая труба 25×25 мм", "5 м", "AISI 304", 1.2, 2.0).presentationText()
        assertEquals("Общая длина: 5 м", part.dimensions)
        assertNull(part.quantity)
    }
    @Test fun simplePartAndTrayVisibility() {
        for (title in listOf("Отверстие для смесителя", "Задний борт", "Регулируемая опора")) {
            val part = StationPart(title, "—", "—", 0.0, 0.0, 4).presentationText()
            assertNull(part.dimensions)
            assertNull(part.material)
            assertNull(part.weight)
            assertEquals("Количество: 4 шт", part.quantity)
        }
        val tray = StationPart("Каплесборник", "300×150 мм", "AISI 304", 1.2, 0.0).presentationText()
        assertNull(tray.quantity)
        assertNull(tray.weight)
    }
}
