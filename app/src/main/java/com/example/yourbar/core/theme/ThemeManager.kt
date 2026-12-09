package com.example.yourbar.core.theme

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate

/** Stores the user's appearance choice and applies it before activities are created. */
enum class AppTheme(val preferenceValue: String, val nightMode: Int) {
    SYSTEM("system", AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM),
    LIGHT("light", AppCompatDelegate.MODE_NIGHT_NO),
    DARK("dark", AppCompatDelegate.MODE_NIGHT_YES)
}

object ThemeManager {
    private const val PREFERENCES_NAME = "yourbar_appearance"
    private const val KEY_THEME_MODE = "theme_mode"

    fun getSelectedTheme(context: Context): AppTheme {
        val storedValue = context.getSharedPreferences(
            PREFERENCES_NAME,
            Context.MODE_PRIVATE
        ).getString(KEY_THEME_MODE, AppTheme.SYSTEM.preferenceValue)

        return AppTheme.values().firstOrNull { it.preferenceValue == storedValue }
            ?: AppTheme.SYSTEM
    }

    fun applySavedTheme(context: Context) {
        AppCompatDelegate.setDefaultNightMode(getSelectedTheme(context).nightMode)
    }

    fun setTheme(context: Context, theme: AppTheme) {
        if (getSelectedTheme(context) == theme) return

        context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_THEME_MODE, theme.preferenceValue)
            .apply()

        AppCompatDelegate.setDefaultNightMode(theme.nightMode)
    }
}
