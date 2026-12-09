package com.example.yourbar.activity.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavBackStackEntry
import org.koin.core.context.GlobalContext

/** Keep Koin definitions unchanged, and scope each model to its own destination. */
@Composable
internal inline fun <reified T : ViewModel> routeViewModel(entry: NavBackStackEntry): T = remember(entry) {
    val factory = object : ViewModelProvider.Factory {
        override fun <VM : ViewModel> create(modelClass: Class<VM>): VM {
            return requireNotNull(modelClass.cast(GlobalContext.get().get<T>()))
        }
    }
    ViewModelProvider(entry, factory)[T::class.java]
}
