package com.example.yourbar.activity.navigation

import com.example.yourbar.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BottomBarPolicyTest {
    @Test fun userHasOnlyOriginalThreeTabs() {
        assertEquals(listOf(BottomTab.Assembly, BottomTab.Cart, BottomTab.Profile), visibleBottomTabs(false))
    }

    @Test fun adminHasOriginalFiveTabsInOrder() {
        assertEquals(listOf(BottomTab.Assembly, BottomTab.Cart, BottomTab.Price, BottomTab.WorkPrice, BottomTab.Profile), visibleBottomTabs(true))
    }

    @Test fun selectionTracksDestinationAndBackNavigation() {
        assertEquals(BottomTab.Profile, selectedBottomTab(R.id.dest_profile, BottomTab.Assembly, false))
        assertEquals(BottomTab.Cart, selectedBottomTab(R.id.dest_cart, BottomTab.Profile, false))
        assertEquals(BottomTab.Assembly, selectedBottomTab(R.id.dest_assembly, BottomTab.Cart, false))
    }

    @Test fun nestedDestinationRetainsSelection() {
        assertEquals(BottomTab.Cart, selectedBottomTab(R.id.userStationDetailsFragment, BottomTab.Cart, false))
        assertEquals(BottomTab.Assembly, selectedBottomTab(R.id.calc_budget_fragment, BottomTab.Assembly, true))
    }

    @Test fun userCannotSelectAdminTabs() {
        assertEquals(BottomTab.Cart, selectedBottomTab(R.id.dest_price, BottomTab.Cart, false))
        assertEquals(BottomTab.Assembly, selectedBottomTab(R.id.dest_price, BottomTab.Price, false))
    }

    @Test fun calculatorsAndAdminDetailsHideBar() {
        listOf(R.id.calc_budget_fragment, R.id.calc_premium_fragment, R.id.calc_perfectum_fragment,
            R.id.calc_exclusive_fragment, R.id.stationDetailsFragment).forEach { assertTrue(hideBottomBarFor(it)) }
    }

    @Test fun primaryScreensAndUserDetailsShowBar() {
        visibleBottomTabs(true).forEach { assertFalse(hideBottomBarFor(it.destinationId)) }
        assertFalse(hideBottomBarFor(R.id.userStationDetailsFragment))
    }
}
