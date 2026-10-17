package com.example.yourbar.di

import com.example.yourbar.price.data.repository.PriceRepository
import com.example.yourbar.db.AppDatabase
import org.koin.dsl.module

val priceModule = module {
    single { get<AppDatabase>().priceDao() }
    single { PriceRepository(get()) }
}
