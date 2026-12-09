package com.example.yourbar.profile.domain.usecase

import com.example.yourbar.profile.domain.repository.ProfileRepository

class SaveProfileUseCase(private val repository: ProfileRepository) {
    operator fun invoke(name: String, password: String) =
        repository.saveProfile(name, password)
}
