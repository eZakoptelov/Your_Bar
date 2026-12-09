package com.example.yourbar.profile.domain.usecase

import com.example.yourbar.profile.domain.repository.ProfileRepository

class UpdateProfileLastLoginUseCase(private val repository: ProfileRepository) {
    operator fun invoke() = repository.updateLastLogin()
}
