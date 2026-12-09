package com.example.yourbar.activity.navigation

import com.example.yourbar.R

internal const val STATION_ARG = "station"

/** Logical screen keys are independent of Navigation Compose's generated IDs. */
internal enum class AppRoute(val key: Int, val path: String, val hasStation: Boolean = false) {
    Assembly(R.id.dest_assembly, "assembly"),
    Cart(R.id.dest_cart, "cart"),
    Price(R.id.dest_price, "price"),
    WorkPrice(R.id.dest_work_price, "work-price"),
    Profile(R.id.dest_profile, "profile"),
    Budget(R.id.dest_budget, "category-budget"),
    Premium(R.id.dest_premium, "category-premium"),
    Perfectum(R.id.dest_perfectum, "category-perfectum"),
    Exclusive(R.id.dest_exclusive, "category-exclusive"),
    CalculateBudget(R.id.calc_budget_fragment, "calculate-budget", true),
    CalculatePremium(R.id.calc_premium_fragment, "calculate-premium"),
    CalculatePerfectum(R.id.calc_perfectum_fragment, "calculate-perfectum"),
    CalculateExclusive(R.id.calc_exclusive_fragment, "calculate-exclusive"),
    AdminDetails(R.id.stationDetailsFragment, "admin-details", true),
    UserDetails(R.id.userStationDetailsFragment, "user-details", true);

    val pattern: String get() = if (hasStation) "$path?$STATION_ARG={$STATION_ARG}" else path

    companion object {
        fun fromKey(key: Int) = entries.first { it.key == key }
        fun fromPattern(pattern: String?) = entries.firstOrNull { it.pattern == pattern }
    }
}

