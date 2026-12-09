package com.example.yourbar.di

import com.example.yourbar.activity.LoginViewModel
import com.example.yourbar.profile.data.repository.ProfileRepositoryImpl
import com.example.yourbar.profile.domain.repository.ProfileRepository
import com.example.yourbar.profile.domain.usecase.ClearProfileUseCase
import com.example.yourbar.profile.domain.usecase.GetProfileNameUseCase
import com.example.yourbar.profile.domain.usecase.SaveProfileUseCase
import com.example.yourbar.profile.domain.usecase.UpdateProfileLastLoginUseCase
import com.example.yourbar.profile.presentation.viewmodel.ProfileViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val profileModule = module {
    single<ProfileRepository> { ProfileRepositoryImpl(androidContext()) }

    factory { GetProfileNameUseCase(get()) }
    factory { SaveProfileUseCase(get()) }
    factory { ClearProfileUseCase(get()) }
    factory { UpdateProfileLastLoginUseCase(get()) }

    viewModel { ProfileViewModel(get(), get(), get()) }
    viewModel { LoginViewModel(get(), get()) }
}
