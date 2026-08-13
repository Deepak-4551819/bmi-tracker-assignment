package com.justunfold.bmitracker.domain.model

import com.justunfold.bmitracker.utils.Gender

data class UserProfile(
    val id: String,
    val name: String,
    val gender: Gender,
    val birthDateInMillis: Long,
    val heightCm: Double,
    val currentWeightKg: Double,
    val currentBmi: Double
)