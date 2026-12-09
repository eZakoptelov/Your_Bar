package com.example.yourbar.budget.presentation.compose

/** The original scroll transform, without any dependency on Android or Compose. */
internal fun budgetScrollFraction(buttonTop: Float, scrollY: Float, fadeZone: Float): Float =
    ((buttonTop - scrollY) / fadeZone + 1f).coerceIn(0f, 1f)
