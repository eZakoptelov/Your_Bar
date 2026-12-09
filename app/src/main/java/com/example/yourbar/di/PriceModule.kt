package com.example.yourbar.di

import com.example.yourbar.core.data.local.AppDatabase
import com.example.yourbar.price.data.repository.PriceRepositoryImpl
import com.example.yourbar.price.domain.repository.PriceRepository
import com.example.yourbar.price.domain.usecase.LoadPricesUseCase
import com.example.yourbar.price.domain.usecase.ObservePricesUseCase
import com.example.yourbar.price.domain.usecase.SavePricesUseCase
import com.example.yourbar.price.presentation.viewmodel.PriceViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val priceModule = module {
    single { get<AppDatabase>().priceDao() }
    single<PriceRepository> { PriceRepositoryImpl(get()) }

    factory { ObservePricesUseCase(get()) }
    factory { LoadPricesUseCase(get()) }
    factory { SavePricesUseCase(get()) }

    viewModel { PriceViewModel(get(), get()) }
}
