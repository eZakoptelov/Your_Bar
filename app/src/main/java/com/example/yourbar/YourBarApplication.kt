package com.example.yourbar

import android.app.Application
import com.example.yourbar.core.theme.ThemeManager
import com.example.yourbar.di.budgetModule
import com.example.yourbar.di.cartModule
import com.example.yourbar.di.databaseModule
import com.example.yourbar.di.priceModule
import com.example.yourbar.di.workPriceModule
import com.example.yourbar.di.profileModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class YourBarApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        ThemeManager.applySavedTheme(this)

        startKoin {
            androidContext(this@YourBarApplication)
            modules(
                databaseModule,
                budgetModule,
                cartModule,
                workPriceModule,
                priceModule,
                profileModule
            )
        }
    }
}
