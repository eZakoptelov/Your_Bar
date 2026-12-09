package com.example.yourbar.budget.presentation.compose

import org.junit.Assert.assertEquals
import org.junit.Test

class BudgetScrollEffectTest {
    @Test fun firstButtonAtRest() {
        assertEquals(1f, budgetScrollFraction(0f, 0f, 220f), 0.0001f)
    }

    @Test fun buttonBelowTopStaysFullSize() {
        assertEquals(1f, budgetScrollFraction(315f, 100f, 220f), 0.0001f)
    }

    @Test fun halfwayThroughFadeZone() {
        assertEquals(0.5f, budgetScrollFraction(105f, 215f, 220f), 0.0001f)
    }

    @Test fun topOfFadeZone() {
        assertEquals(0f, budgetScrollFraction(0f, 220f, 220f), 0.0001f)
    }

    @Test fun aboveFadeZoneClampsToMinimum() {
        assertEquals(0f, budgetScrollFraction(0f, 900f, 220f), 0.0001f)
    }
}
