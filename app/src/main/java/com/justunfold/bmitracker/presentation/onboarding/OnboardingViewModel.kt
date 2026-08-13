package com.justunfold.bmitracker.presentation.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.justunfold.bmitracker.domain.model.UserProfile
import com.justunfold.bmitracker.domain.repository.UserProfileRepository
import com.justunfold.bmitracker.utils.Gender
import com.justunfold.bmitracker.utils.HeightUnit
import com.justunfold.bmitracker.utils.UnitConverter
import com.justunfold.bmitracker.utils.WeightUnit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

class OnboardingViewModel(
    private val repository: UserProfileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    fun onNameChange(name: String) = _uiState.update { it.copy(name = name, errorMessage = null) }
    fun onWeightChange(weight: String) = _uiState.update { it.copy(weightInput = weight, errorMessage = null) }
    fun onWeightUnitToggle(unit: WeightUnit) = _uiState.update { it.copy(weightUnit = unit) }
    fun onHeightChange(height: String) = _uiState.update { it.copy(heightInput = height, errorMessage = null) }
    fun onHeightUnitToggle(unit: HeightUnit) = _uiState.update { it.copy(heightUnit = unit) }
    fun onGenderSelect(gender: Gender) = _uiState.update { it.copy(gender = gender) }
    fun onBirthDateSelect(millis: Long) = _uiState.update { it.copy(birthDateInMillis = millis, errorMessage = null) }

    fun submitOnboarding() = viewModelScope.launch {
        val state = _uiState.value

        // Validation Checks
        if (state.name.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please enter your name.") }
            return@launch
        }

        val rawWeight = state.weightInput.toDoubleOrNull()
        if (rawWeight == null || rawWeight <= 0 || rawWeight > 500) {
            _uiState.update { it.copy(errorMessage = "Enter a valid weight value.") }
            return@launch
        }

        val rawHeight = state.heightInput.toDoubleOrNull()
        if (rawHeight == null || rawHeight <= 0 || rawHeight > 300) {
            _uiState.update { it.copy(errorMessage = "Enter a valid height value.") }
            return@launch
        }

        if (state.birthDateInMillis == null) {
            _uiState.update { it.copy(errorMessage = "Please select your birth date.") }
            return@launch
        }

        // Standardize to Metric (KG & CM)
        val weightKg = if (state.weightUnit == WeightUnit.LBS) UnitConverter.lbsToKg(rawWeight) else rawWeight
        val heightCm = if (state.heightUnit == HeightUnit.FT_IN) {
            val totalInches = rawHeight // rawHeight holds total inches from Feet & Inches fields
            UnitConverter.feetAndInchesToCm(0, totalInches)
        } else {
            rawHeight
        }
        val bmi = UnitConverter.calculateBmi(weightKg, heightCm)

        val profile = UserProfile(
            id = UUID.randomUUID().toString(),
            name = state.name.trim(),
            gender = state.gender,
            birthDateInMillis = state.birthDateInMillis,
            heightCm = heightCm,
            currentWeightKg = weightKg,
            currentBmi = bmi
        )

        repository.saveUserProfile(profile)
        _uiState.update { it.copy(isSavedSuccessfully = true) }
    }
}