package com.example.yourbar.profile.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.yourbar.profile.domain.usecase.ClearProfileUseCase
import com.example.yourbar.profile.domain.usecase.GetProfileNameUseCase
import com.example.yourbar.profile.domain.usecase.SaveProfileUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ProfileUiState(
    val profileName: String? = null
) {
    val hasProfile: Boolean get() = !profileName.isNullOrBlank()
}

class ProfileViewModel(
    private val getProfileName: GetProfileNameUseCase,
    private val saveProfile: SaveProfileUseCase,
    private val clearProfile: ClearProfileUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        _uiState.value = ProfileUiState(getProfileName())
    }

    fun save(name: String, password: String) {
        viewModelScope.launch {
            saveProfile(name, password)
            refresh()
        }
    }

    fun logout() {
        viewModelScope.launch {
            clearProfile()
            refresh()
        }
    }

    fun isAdminPasswordValid(password: String): Boolean = password == ADMIN_PASSWORD

    private companion object {
        const val ADMIN_PASSWORD = "1234"
    }
}
