package com.justunfold.bmitracker.domain.model

import androidx.compose.ui.graphics.Color

data class BmiDetails(
    val bmiValue: Double,
    val category: String,
    val color: Color,
    val healthyWeightRangeMinKg: Double,
    val healthyWeightRangeMaxKg: Double
) {
    companion object {
        fun fromBmi(bmi: Double, heightCm: Double): BmiDetails {
            val category: String
            val color: Color

            when {
                bmi < 18.5 -> {
                    category = "Underweight"
                    color = Color(0xFF64B5F6) // Light Blue
                }
                bmi in 18.5..24.9 -> {
                    category = "Normal Weight"
                    color = Color(0xFF81C784) // Green
                }
                bmi in 25.0..29.9 -> {
                    category = "Overweight"
                    color = Color(0xFFFFB74D) // Orange
                }
                else -> {
                    category = "Obese"
                    color = Color(0xEFE57373) // Red
                }
            }

            val heightMeters = heightCm / 100.0
            val minKg = 18.5 * heightMeters * heightMeters
            val maxKg = 24.9 * heightMeters * heightMeters

            return BmiDetails(
                bmiValue = (Math.round(bmi * 10.0) / 10.0),
                category = category,
                color = color,
                healthyWeightRangeMinKg = (Math.round(minKg * 10.0) / 10.0),
                healthyWeightRangeMaxKg = (Math.round(maxKg * 10.0) / 10.0)
            )
        }
    }
}