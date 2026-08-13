package com.justunfold.bmitracker.presentation.profiles

import com.justunfold.bmitracker.domain.model.UserProfile

data class ProfilesUiState(
    val profiles: List<UserProfile> = emptyList(),
    val activeProfileId: String? = null,
    val showAddProfileDialog: Boolean = false
)