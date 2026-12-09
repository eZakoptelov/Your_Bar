package com.example.yourbar.activity.compose

import org.junit.Assert.assertEquals
import org.junit.Test

class WelcomeMessageTest {
    @Test
    fun greetingMatchesOriginalForAllHoursWithAndWithoutProfile() {
        for (hour in 0..23) {
            val expected = when {
                hour < 6 -> "Доброй ночи"
                hour < 12 -> "Доброе утро"
                hour < 18 -> "Добрый день"
                else -> "Добрый вечер"
            }
            assertEquals(expected, welcomeMessage(hour, null))
            assertEquals("$expected,\nИван", welcomeMessage(hour, "Иван"))
        }
    }
}
