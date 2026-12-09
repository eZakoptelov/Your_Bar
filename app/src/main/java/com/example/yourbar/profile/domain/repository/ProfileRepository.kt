package com.example.yourbar.profile.domain.repository

interface ProfileRepository {
    fun getProfileName(): String?
    fun getProfilePassword(): String?
    fun saveProfile(name: String, password: String)
    fun updateLastLogin()
    fun clearProfile()
}
