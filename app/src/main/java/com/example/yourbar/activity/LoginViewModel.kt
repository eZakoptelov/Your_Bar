package com.example.yourbar.activity

import androidx.lifecycle.ViewModel
import com.example.yourbar.profile.domain.usecase.GetProfileNameUseCase
import com.example.yourbar.profile.domain.usecase.UpdateProfileLastLoginUseCase

class LoginViewModel(
    private val getProfileName: GetProfileNameUseCase,
    private val updateProfileLastLogin: UpdateProfileLastLoginUseCase
) : ViewModel() {

    fun resolveProfileName(): String? = getProfileName()

    fun updateLastLogin() = updateProfileLastLogin()
}
