package com.justunfold.bmitracker.presentation.onboarding

import com.justunfold.bmitracker.utils.Gender
import com.justunfold.bmitracker.utils.HeightUnit
import com.justunfold.bmitracker.utils.WeightUnit

data class OnboardingUiState(
    val name: String = "",
    val weightInput: String = "",
    val weightUnit: WeightUnit = WeightUnit.KGS,
    val heightInput: String = "",
    val heightUnit: HeightUnit = HeightUnit.CM,
    val gender: Gender = Gender.MALE,
    val birthDateInMillis: Long? = null,
    val errorMessage: String? = null,
    val isSavedSuccessfully: Boolean = false
)