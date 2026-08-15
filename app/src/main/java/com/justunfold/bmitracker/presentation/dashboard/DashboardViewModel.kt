package com.justunfold.bmitracker.presentation.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.justunfold.bmitracker.domain.model.UserProfile
import com.justunfold.bmitracker.domain.repository.UserProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface DashboardUiState {
    object Loading : DashboardUiState
    object Empty : DashboardUiState
    data class Success(val activeProfile: UserProfile) : DashboardUiState
}

class DashboardViewModel(
    private val repository: UserProfileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<DashboardUiState>(DashboardUiState.Loading)
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        loadActiveProfile()
    }

    fun loadActiveProfile() = viewModelScope.launch {
        repository.getUserProfiles().collect { profiles ->
            if (profiles.isNotEmpty()) {
                _uiState.value = DashboardUiState.Success(activeProfile = profiles.first())
            } else {
                _uiState.value = DashboardUiState.Empty
            }
        }
    }
}
