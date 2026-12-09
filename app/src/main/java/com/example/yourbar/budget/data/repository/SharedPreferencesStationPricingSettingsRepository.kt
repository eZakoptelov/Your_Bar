package com.example.yourbar.budget.data.repository

import android.content.Context
import com.example.yourbar.budget.domain.calculator.models.StationPricingSettings
import com.example.yourbar.budget.domain.calculator.repository.StationPricingSettingsRepository
import com.example.yourbar.utils.Constants

class SharedPreferencesStationPricingSettingsRepository(
    context: Context
) : StationPricingSettingsRepository {

    private val preferences = context.applicationContext.getSharedPreferences(
        "prices_settings",
        Context.MODE_PRIVATE
    )

    override fun getSettings() = StationPricingSettings(
        adjustableLegPricePerUnit = preferences
            .getFloat(Constants.KEY_ADJUSTABLE_LEG, 0f).toDouble(),
        sink400x400Price = preferences.getFloat("price_sink_400x400", 0f).toDouble(),
        sink400x500Price = preferences.getFloat("price_sink_400x500", 0f).toDouble(),
        sink500x500Price = preferences.getFloat("price_sink_500x500", 0f).toDouble(),
        sink500x400Price = preferences.getFloat("price_sink_500x400", 0f).toDouble()
    )
}
