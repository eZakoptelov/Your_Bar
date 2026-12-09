package com.example.yourbar.di

import com.example.yourbar.cart.data.repository.CartRepositoryImpl
import com.example.yourbar.cart.data.storage.StationPhotoRepositoryImpl
import com.example.yourbar.cart.domain.calculator.CartPriceCalculator
import com.example.yourbar.cart.domain.repository.CartRepository
import com.example.yourbar.cart.domain.repository.StationPhotoRepository
import com.example.yourbar.cart.domain.usecase.AddToCartUseCase
import com.example.yourbar.cart.domain.usecase.CalculateCartTotalUseCase
import com.example.yourbar.cart.domain.usecase.ClearCartUseCase
import com.example.yourbar.cart.domain.usecase.ObserveCartItemsUseCase
import com.example.yourbar.cart.domain.usecase.RemoveCartItemUseCase
import com.example.yourbar.cart.domain.usecase.UpdateCartItemUseCase
import com.example.yourbar.cart.presentation.viewmodel.CartViewModel
import com.example.yourbar.cart.presentation.viewmodel.UserStationDetailsViewModel
import com.example.yourbar.core.data.local.AppDatabase
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val cartModule = module {

    single { get<AppDatabase>().cartDao() }

    single<CartRepository> {
        CartRepositoryImpl(get())
    }

    single<StationPhotoRepository> {
        StationPhotoRepositoryImpl(androidContext())
    }

    factory { AddToCartUseCase(get()) }
    factory { CalculateCartTotalUseCase(get()) }
    factory { ObserveCartItemsUseCase(get()) }
    factory { RemoveCartItemUseCase(get()) }
    factory { ClearCartUseCase(get()) }
    factory { UpdateCartItemUseCase(get()) }

    factory { CartPriceCalculator() }

    viewModel {
        CartViewModel(
            observeCartItems = get(),
            observePrices = get(),
            observeWeldingPrices = get(),
            observeLocksmithPrices = get(),
            calculateCartTotal = get(),
            removeCartItem = get(),
            clearCartUseCase = get(),
            stationPhotoRepository = get()
        )
    }

    viewModel { UserStationDetailsViewModel(get(), get()) }
}
