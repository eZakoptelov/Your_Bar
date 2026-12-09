package com.example.yourbar.profile.data.repository

import android.content.Context
import com.example.yourbar.profile.data.ProfileLocalDataSource
import com.example.yourbar.profile.domain.repository.ProfileRepository

class ProfileRepositoryImpl(context: Context) : ProfileRepository {
    private val appContext = context.applicationContext

    override fun getProfileName(): String? =
        ProfileLocalDataSource.getProfileName(appContext)

    override fun getProfilePassword(): String? =
        ProfileLocalDataSource.getProfilePassword(appContext)

    override fun saveProfile(name: String, password: String) =
        ProfileLocalDataSource.saveProfile(appContext, name, password)

    override fun updateLastLogin() =
        ProfileLocalDataSource.updateLastLogin(appContext)

    override fun clearProfile() =
        ProfileLocalDataSource.clearProfile(appContext)
}
