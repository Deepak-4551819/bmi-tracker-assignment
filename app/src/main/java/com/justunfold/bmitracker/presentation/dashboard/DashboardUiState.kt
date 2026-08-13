package com.justunfold.bmitracker.presentation.dashboard

import com.justunfold.bmitracker.domain.model.BmiDetails
import com.justunfold.bmitracker.domain.model.UserProfile

sealed interface DashboardUiState {
    object Loading : DashboardUiState
    data class Success(
        val activeProfile: UserProfile,
        val bmiDetails: BmiDetails
    ) : DashboardUiState
    object Empty : DashboardUiState
}