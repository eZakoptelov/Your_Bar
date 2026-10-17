
package com.example.yourbar.di

import com.example.yourbar.cart.data.repository.CartRepositoryImpl
import com.example.yourbar.cart.domain.calculator.CartPriceCalculator
import com.example.yourbar.cart.domain.repository.CartRepository
import com.example.yourbar.cart.domain.usecase.AddToCartUseCase
import com.example.yourbar.cart.domain.usecase.CalculateCartTotalUseCase
import com.example.yourbar.db.AppDatabase
import org.koin.dsl.module

val cartModule = module {

    single<CartRepository> {
        CartRepositoryImpl(get())
    }

    factory {
        AddToCartUseCase(get())
    }

    single {
        get<AppDatabase>().cartDao()
    }
    factory { CartPriceCalculator() }

    factory { CalculateCartTotalUseCase(get()) }
}
