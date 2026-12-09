package com.example.yourbar.activity.navigation

import android.net.Uri
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.navOptions
import com.example.yourbar.cart.domain.CartItem
import com.example.yourbar.cart.presentation.navigation.toParcel

/** The existing JSON parcel is safely escaped for a nullable query argument. */
internal fun AppRoute.destination(item: CartItem? = null): String {
    require(item == null || hasStation)
    return if (item == null) path else "$path?$STATION_ARG=${Uri.encode(item.toParcel().json)}"
}

/** Preserve the original special cart back-stack policy, including after saving. */
internal fun NavController.openCartFromBottomBar() {
    if (currentDestination?.route == AppRoute.Cart.pattern) return
    navigate(AppRoute.Cart.path, navOptions {
        popUpTo(graph.id) { inclusive = false }
        launchSingleTop = true
    })
}

internal fun NavController.openBottomTab(tab: BottomTab, isAdmin: Boolean) {
    if (tab !in visibleBottomTabs(isAdmin)) return
    if (tab == BottomTab.Cart) {
        openCartFromBottomBar()
        return
    }
    navigate(AppRoute.fromKey(tab.destinationId).path, navOptions {
        launchSingleTop = true
        restoreState = true
        popUpTo(graph.findStartDestination().id) { saveState = true }
    })
}
