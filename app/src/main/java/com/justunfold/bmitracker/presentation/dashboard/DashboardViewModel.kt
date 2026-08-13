package com.justunfold.bmitracker.presentation.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.justunfold.bmitracker.domain.model.BmiDetails
import com.justunfold.bmitracker.domain.repository.UserProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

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
                val active = profiles.first()
                val details = BmiDetails.fromBmi(active.currentBmi, active.heightCm)
                _uiState.value = DashboardUiState.Success(
                    activeProfile = active,
                    bmiDetails = details
                )
            } else {
                _uiState.value = DashboardUiState.Empty
            }
        }
    }
}