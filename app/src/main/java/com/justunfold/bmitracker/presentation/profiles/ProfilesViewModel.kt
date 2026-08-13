package com.justunfold.bmitracker.presentation.profiles

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.justunfold.bmitracker.domain.model.UserProfile
import com.justunfold.bmitracker.domain.repository.UserProfileRepository
import com.justunfold.bmitracker.utils.Gender
import com.justunfold.bmitracker.utils.UnitConverter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

class ProfilesViewModel(
    private val repository: UserProfileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfilesUiState())
    val uiState: StateFlow<ProfilesUiState> = _uiState.asStateFlow()

    init {
        loadProfiles()
    }

    private fun loadProfiles() = viewModelScope.launch {
        repository.getUserProfiles().collect { list ->
            _uiState.update { state ->
                state.copy(
                    profiles = list,
                    activeProfileId = state.activeProfileId ?: list.firstOrNull()?.id
                )
            }
        }
    }

    fun selectProfile(profileId: String) = viewModelScope.launch {
        repository.setActiveProfileId(profileId)
        _uiState.update { it.copy(activeProfileId = profileId) }
    }

    fun showAddDialog(show: Boolean) {
        _uiState.update { it.copy(showAddProfileDialog = show) }
    }

    fun createNewProfile(name: String, weightKg: Double, heightCm: Double, gender: Gender) = viewModelScope.launch {
        val newProfile = UserProfile(
            id = UUID.randomUUID().toString(),
            name = name,
            gender = gender,
            birthDateInMillis = System.currentTimeMillis(),
            heightCm = heightCm,
            currentWeightKg = weightKg,
            currentBmi = UnitConverter.calculateBmi(weightKg, heightCm)
        )
        repository.saveUserProfile(newProfile)
        showAddDialog(false)
    }
}