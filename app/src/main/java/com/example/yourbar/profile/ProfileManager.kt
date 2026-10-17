package com.example.yourbar.profile

import android.content.Context
import java.util.concurrent.TimeUnit

object ProfileManager {

    private const val PREFS = "profile_prefs"
    private const val KEY_NAME = "profile_name"
    private const val KEY_PASSWORD = "profile_password"
    private const val KEY_LAST_LOGIN = "last_login_ts"

    private val WEEK_MILLIS = TimeUnit.DAYS.toMillis(7)

    fun saveProfile(context: Context, name: String, password: String) {
        val now = System.currentTimeMillis()
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY_NAME, name)
            .putString(KEY_PASSWORD, password)
            .putLong(KEY_LAST_LOGIN, now)
            .apply()
    }

    fun updateLastLogin(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putLong(KEY_LAST_LOGIN, System.currentTimeMillis())
            .apply()
    }

    /** Возвращает имя профиля или null, если профиля нет или он истёк (неделя без входа). */
    fun getProfileName(context: Context): String? {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val lastLogin = prefs.getLong(KEY_LAST_LOGIN, 0)
        if (lastLogin == 0L) return null
        if (System.currentTimeMillis() - lastLogin > WEEK_MILLIS) {
            clearProfile(context)
            return null
        }
        return prefs.getString(KEY_NAME, null)
    }

    fun getProfilePassword(context: Context): String? =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_PASSWORD, null)

    fun hasProfile(context: Context): Boolean = getProfileName(context) != null

    fun clearProfile(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().clear().apply()
    }
}
