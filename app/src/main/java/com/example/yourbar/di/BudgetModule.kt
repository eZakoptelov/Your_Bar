package com.example.yourbar.di

import com.example.yourbar.budget.data.repository.SharedPreferencesStationPricingSettingsRepository
import com.example.yourbar.budget.domain.calculator.repository.StationPricingSettingsRepository
import com.example.yourbar.budget.domain.calculator.usecase.CalculateBudgetUseCase
import com.example.yourbar.budget.domain.calculator.usecase.CalculatePipeMetersUseCase
import com.example.yourbar.budget.domain.calculator.usecase.CalculateParamsUseCase
import com.example.yourbar.budget.domain.calculator.usecase.GetStationDetailsUseCase
import com.example.yourbar.budget.presentation.viewmodel.BudgetCalculatorViewModel
import com.example.yourbar.budget.presentation.viewmodel.StationDetailsViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val budgetModule = module {

    single { CalculateBudgetUseCase() }
    single { CalculatePipeMetersUseCase() }
    factory { CalculateParamsUseCase(get()) }
    factory { GetStationDetailsUseCase(get()) }

    single<StationPricingSettingsRepository> {
        SharedPreferencesStationPricingSettingsRepository(androidContext())
    }

    viewModel {
        BudgetCalculatorViewModel(
            calculateParamsUseCase = get(),
            calculatePipeMetersUseCase = get(),
            addToCartUseCase = get(),
            updateCartItemUseCase = get(),
            stationPricingSettingsRepository = get()
        )
    }

    viewModel { StationDetailsViewModel(get()) }
}
