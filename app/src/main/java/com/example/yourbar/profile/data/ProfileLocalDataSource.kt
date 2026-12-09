package com.example.yourbar.profile.data

import android.content.Context
import com.example.yourbar.utils.Constants
import java.util.concurrent.TimeUnit

object ProfileLocalDataSource {



    private val WEEK_MILLIS = TimeUnit.DAYS.toMillis(7)

    fun saveProfile(context: Context, name: String, password: String) {
        val now = System.currentTimeMillis()
        context.getSharedPreferences(Constants.PREFS, Context.MODE_PRIVATE).edit()
            .putString(Constants.KEY_NAME, name)
            .putString(Constants.KEY_PASSWORD, password)
            .putLong(Constants.KEY_LAST_LOGIN, now)
            .apply()
    }

    fun updateLastLogin(context: Context) {
        context.getSharedPreferences(Constants.PREFS, Context.MODE_PRIVATE).edit()
            .putLong(Constants.KEY_LAST_LOGIN, System.currentTimeMillis())
            .apply()
    }

    /** Возвращает имя профиля или null, если профиля нет или он истёк (неделя без входа). */
    fun getProfileName(context: Context): String? {
        val prefs = context.getSharedPreferences(Constants.PREFS, Context.MODE_PRIVATE)
        val lastLogin = prefs.getLong(Constants.KEY_LAST_LOGIN, 0)
        if (lastLogin == 0L) return null
        if (System.currentTimeMillis() - lastLogin > WEEK_MILLIS) {
            clearProfile(context)
            return null
        }
        return prefs.getString(Constants.KEY_NAME, null)
    }

    fun getProfilePassword(context: Context): String? =
        context.getSharedPreferences(Constants.PREFS, Context.MODE_PRIVATE)
            .getString(Constants.KEY_PASSWORD, null)

    fun hasProfile(context: Context): Boolean = getProfileName(context) != null

    fun clearProfile(context: Context) {
        context.getSharedPreferences(Constants.PREFS, Context.MODE_PRIVATE).edit().clear().apply()
    }
}
