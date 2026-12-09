package com.example.yourbar.activity.navigation

import com.example.yourbar.R

/** Same ordering, resource IDs and permissions as the original bottom_nav_menu. */
internal enum class BottomTab(val destinationId: Int, val iconId: Int, val titleId: Int, val adminOnly: Boolean = false) {
    Assembly(R.id.dest_assembly, R.drawable.ic_build_2, R.string.assembling),
    Cart(R.id.dest_cart, R.drawable.ic_shopping_cart_2, R.string.Cart),
    Price(R.id.dest_price, R.drawable.ic_price, R.string.price_label, true),
    WorkPrice(R.id.dest_work_price, R.drawable.ic_work_price, R.string.work_price, true),
    Profile(R.id.dest_profile, R.drawable.ic_profile, R.string.profile)
}

internal fun visibleBottomTabs(isAdmin: Boolean): List<BottomTab> =
    BottomTab.entries.filter { isAdmin || !it.adminOnly }

internal fun selectedBottomTab(destinationId: Int?, previous: BottomTab, isAdmin: Boolean): BottomTab {
    val tabs = visibleBottomTabs(isAdmin)
    return tabs.firstOrNull { it.destinationId == destinationId }
        ?: previous.takeIf { it in tabs }
        ?: BottomTab.Assembly
}

internal fun hideBottomBarFor(destinationId: Int?): Boolean = when (destinationId) {
    R.id.calc_budget_fragment,
    R.id.calc_premium_fragment,
    R.id.calc_perfectum_fragment,
    R.id.calc_exclusive_fragment,
    R.id.stationDetailsFragment -> true
    else -> false
}

