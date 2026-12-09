package com.example.yourbar.budget.domain.calculator.repository

import com.example.yourbar.budget.domain.calculator.models.StationPricingSettings

interface StationPricingSettingsRepository {
    fun getSettings(): StationPricingSettings
}
