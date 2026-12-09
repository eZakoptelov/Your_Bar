package com.example.yourbar.activity.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppRouteTest {
    @Test fun allOriginalRoutesAreUnique() {
        assertEquals(15, AppRoute.entries.size)
        assertEquals(15, AppRoute.entries.map { it.key }.distinct().size)
        assertEquals(15, AppRoute.entries.map { it.pattern }.distinct().size)
    }

    @Test fun lookupRoundTripsForAllDestinations() {
        AppRoute.entries.forEach { route ->
            assertEquals(route, AppRoute.fromKey(route.key))
            assertEquals(route, AppRoute.fromPattern(route.pattern))
        }
        assertEquals(null, AppRoute.fromPattern(null))
        assertEquals(null, AppRoute.fromPattern("unknown"))
    }

    @Test fun stationArgumentsAreLimitedToEditingAndDetails() {
        assertEquals(setOf(AppRoute.CalculateBudget, AppRoute.AdminDetails, AppRoute.UserDetails),
            AppRoute.entries.filter { it.hasStation }.toSet())
        assertEquals("calculate-budget?station={station}", AppRoute.CalculateBudget.pattern)
        assertEquals("cart", AppRoute.Cart.pattern)
    }

    @Test fun bottomTabsMapToRoutesAndKeepVisibilityPolicy() {
        visibleBottomTabs(true).forEach { tab ->
            assertFalse(hideBottomBarFor(AppRoute.fromKey(tab.destinationId).key))
        }
        assertTrue(hideBottomBarFor(AppRoute.CalculateBudget.key))
        assertTrue(hideBottomBarFor(AppRoute.AdminDetails.key))
        assertFalse(hideBottomBarFor(AppRoute.UserDetails.key))
    }
}
