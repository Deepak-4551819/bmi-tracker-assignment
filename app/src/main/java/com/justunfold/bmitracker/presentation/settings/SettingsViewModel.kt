package com.justunfold.bmitracker.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.justunfold.bmitracker.domain.repository.UserProfileRepository
import com.justunfold.bmitracker.utils.HeightUnit
import com.justunfold.bmitracker.utils.UnitConverter
import com.justunfold.bmitracker.utils.WeightUnit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val repository: UserProfileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        loadCurrentProfile()
    }

    private fun loadCurrentProfile() = viewModelScope.launch {
        repository.getUserProfiles().collect { profiles ->
            if (profiles.isNotEmpty()) {
                val profile = profiles.first()
                _uiState.update {
                    it.copy(
                        activeProfileId = profile.id,
                        heightInput = profile.heightCm.toInt().toString(),
                        weightInput = profile.currentWeightKg.toInt().toString()
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        heightInput = "170",
                        weightInput = "70"
                    )
                }
            }
        }
    }

    fun onHeightChange(height: String) = _uiState.update { it.copy(heightInput = height, errorMessage = null) }
    fun onHeightUnitToggle(unit: HeightUnit) = _uiState.update { it.copy(heightUnit = unit) }
    fun onWeightChange(weight: String) = _uiState.update { it.copy(weightInput = weight, errorMessage = null) }
    fun onWeightUnitToggle(unit: WeightUnit) = _uiState.update { it.copy(weightUnit = unit) }

    fun updateProfile() = viewModelScope.launch {
        val state = _uiState.value

        val rawHeight = state.heightInput.toDoubleOrNull()
        if (rawHeight == null || rawHeight <= 0 || rawHeight > 300) {
            _uiState.update { it.copy(errorMessage = "Enter a valid height.") }
            return@launch
        }

        val rawWeight = state.weightInput.toDoubleOrNull()
        if (rawWeight == null || rawWeight <= 0 || rawWeight > 500) {
            _uiState.update { it.copy(errorMessage = "Enter a valid weight.") }
            return@launch
        }

        val heightCm = if (state.heightUnit == HeightUnit.FT_IN) {
            val totalInches = rawHeight
            UnitConverter.feetAndInchesToCm(0, totalInches)
        } else {
            rawHeight
        }
        val weightKg = if (state.weightUnit == WeightUnit.LBS) UnitConverter.lbsToKg(rawWeight) else rawWeight

        repository.updateHeightAndWeight(state.activeProfileId, heightCm, weightKg)
        _uiState.update { it.copy(isSaved = true) }
    }
}