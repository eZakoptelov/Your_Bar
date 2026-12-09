package com.example.yourbar.di

import com.example.yourbar.core.data.local.AppDatabase
import org.koin.dsl.module

val databaseModule = module {
    single { AppDatabase.getInstance(get()) }
}
