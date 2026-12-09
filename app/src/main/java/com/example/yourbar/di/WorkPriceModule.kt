package com.example.yourbar.di

import com.example.yourbar.core.data.local.AppDatabase
import com.example.yourbar.workprice.data.repository.WorkPriceRepositoryImpl
import com.example.yourbar.workprice.domain.repository.WorkPriceRepository
import com.example.yourbar.workprice.domain.usecase.ObserveLocksmithPricesUseCase
import com.example.yourbar.workprice.domain.usecase.ObserveWeldingPricesUseCase
import com.example.yourbar.workprice.domain.usecase.SeedWorkPricesUseCase
import com.example.yourbar.workprice.domain.usecase.UpdateWorkPriceUseCase
import com.example.yourbar.workprice.presentation.viewmodel.WorkPriceViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val workPriceModule = module {
    single { get<AppDatabase>().workPriceDao() }
    single<WorkPriceRepository> { WorkPriceRepositoryImpl(get()) }

    factory { ObserveWeldingPricesUseCase(get()) }
    factory { ObserveLocksmithPricesUseCase(get()) }
    factory { SeedWorkPricesUseCase(get()) }
    factory { UpdateWorkPriceUseCase(get()) }

    viewModel { WorkPriceViewModel(get(), get(), get(), get()) }
}
