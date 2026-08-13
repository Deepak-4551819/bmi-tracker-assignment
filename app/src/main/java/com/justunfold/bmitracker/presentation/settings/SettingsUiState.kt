package com.justunfold.bmitracker.presentation.settings

import com.justunfold.bmitracker.utils.HeightUnit
import com.justunfold.bmitracker.utils.WeightUnit

data class SettingsUiState(
    val activeProfileId: String = "",
    val heightInput: String = "",
    val heightUnit: HeightUnit = HeightUnit.CM,
    val weightInput: String = "",
    val weightUnit: WeightUnit = WeightUnit.KGS,
    val isSaved: Boolean = false,
    val errorMessage: String? = null
)