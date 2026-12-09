package com.example.yourbar.profile.domain.usecase

import com.example.yourbar.profile.domain.repository.ProfileRepository

class ClearProfileUseCase(private val repository: ProfileRepository) {
    operator fun invoke() = repository.clearProfile()
}
