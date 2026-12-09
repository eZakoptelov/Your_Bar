package com.example.yourbar.activity.compose

internal fun welcomeMessage(hour: Int, profileName: String?): String {
    val greeting = when (hour) {
        in 6..11 -> "Доброе утро"
        in 12..17 -> "Добрый день"
        in 18..24 -> "Добрый вечер"
        else -> "Доброй ночи"
    }
    return if (profileName != null) "$greeting,\n$profileName" else greeting
}
