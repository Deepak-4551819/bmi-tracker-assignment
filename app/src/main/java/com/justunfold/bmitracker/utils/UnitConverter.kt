package com.justunfold.bmitracker.utils

enum class WeightUnit { KGS, LBS }
enum class HeightUnit { CM, INCHES }
enum class Gender { MALE, FEMALE, OTHER }

object UnitConverter {
    // Weight Conversions
    fun lbsToKg(lbs: Double): Double = lbs * 0.45359237
    fun kgToLbs(kg: Double): Double = kg / 0.45359237

    // Height Conversions
    fun inchesToCm(inches: Double): Double = inches * 2.54
    fun cmToInches(cm: Double): Double = cm / 2.54

    // Formula: BMI = kg / (m^2)
    fun calculateBmi(weightKg: Double, heightCm: Double): Double {
        if (heightCm <= 0.0) return 0.0
        val heightMeters = heightCm / 100.0
        return weightKg / (heightMeters * heightMeters)
    }

    fun getBmiCategory(bmi: Double): String {
        return when {
            bmi < 18.5 -> "Underweight"
            bmi in 18.5..24.9 -> "Normal weight"
            bmi in 25.0..29.9 -> "Overweight"
            else -> "Obese"
        }
    }
}