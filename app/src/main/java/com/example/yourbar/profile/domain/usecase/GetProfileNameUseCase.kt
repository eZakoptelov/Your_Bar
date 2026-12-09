package com.example.yourbar.profile.domain.usecase

import com.example.yourbar.profile.domain.repository.ProfileRepository

class GetProfileNameUseCase(private val repository: ProfileRepository) {
    operator fun invoke(): String? = repository.getProfileName()
}
