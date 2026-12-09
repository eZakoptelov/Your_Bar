package com.example.yourbar.price.presentation.compose

import com.example.yourbar.core.compose.isPriceInput
import com.example.yourbar.price.domain.models.BudgetPrices
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PriceFieldsTest {
    @Test fun allTwelveFieldsRoundTrip() {
        val prices = BudgetPrices(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0, 9.0, 10.0, 11.0, 12.0)
        assertEquals(prices, prices.toPriceFields().toBudgetPrices())
    }
    @Test fun fieldOrderMatchesModel() {
        val prices = (1..12).map { it.toString() }.toBudgetPrices()
        assertEquals(1.0, prices.aisi304PerKg, 0.0)
        assertEquals(10.0, prices.sink500x500PerPiece, 0.0)
        assertEquals(11.0, prices.sink500x400PerPiece, 0.0)
        assertEquals(12.0, prices.rinserPerPiece, 0.0)
    }
    @Test fun emptyFieldsRepresentZero() {
        assertEquals(BudgetPrices(), List(12) { "" }.toBudgetPrices())
        assertEquals(List(12) { "" }, BudgetPrices().toPriceFields())
    }
    @Test fun decimalCommaAndDot() {
        val prices = listOf("12,50", "24.75") + List(10) { "" }
        assertEquals(12.5, prices.toBudgetPrices().aisi304PerKg, 0.0)
        assertEquals(24.75, prices.toBudgetPrices().aisi430PerKg, 0.0)
        assertTrue(isPriceInput("12,50", true))
        assertTrue(isPriceInput("24.75", true))
    }
    @Test fun invalidDecimalInput() {
        for (text in listOf("-2", "1.2,3", "NaN", "1e5", "9".repeat(400))) {
            assertFalse(isPriceInput(text, true))
        }
        assertTrue(isPriceInput("", true))
        assertTrue(isPriceInput("10,", true))
    }
    @Test fun workPriceRequiresNonnegativeInt() {
        for (text in listOf("-1", "1.5", "1,5", "2147483648", "abc")) {
            assertFalse(isPriceInput(text, false))
        }
        for (text in listOf("", "0", "25", "2147483647")) {
            assertTrue(isPriceInput(text, false))
        }
    }
}
