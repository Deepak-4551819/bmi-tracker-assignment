package com.justunfold.bmitracker.utils

import androidx.compose.ui.graphics.Color
import kotlin.math.pow
import kotlin.math.roundToInt

enum class WeightUnit { KGS, LBS }
enum class HeightUnit { CM, FT_IN }
enum class Gender { MALE, FEMALE, OTHER }

enum class BmiCategory(val title: String, val color: Color, val description: String) {
    UNDERWEIGHT("Underweight", Color(0xFF42A5F5), "Below 18.5 BMI. Consider consulting a nutritionist."),
    NORMAL("Normal Weight", Color(0xFF66BB6A), "18.5 – 24.9 BMI. Healthy range! Keep it up."),
    OVERWEIGHT("Overweight", Color(0xFFFFA726), "25.0 – 29.9 BMI. Slightly above ideal range."),
    OBESE("Obese", Color(0xFFEF5350), "30.0+ BMI. High health risk. Consult a physician.")
}

object UnitConverter {

    // Weight Conversions
    fun lbsToKg(lbs: Double): Double = lbs * 0.45359237
    fun kgToLbs(kg: Double): Double = kg / 0.45359237

    // Height Conversions
    fun feetAndInchesToCm(feet: Int, inches: Double): Double {
        val totalInches = (feet * 12) + inches
        return totalInches * 2.54
    }

    fun cmToFeetAndInches(cm: Double): Pair<Int, Double> {
        val totalInches = cm / 2.54
        val feet = (totalInches / 12).toInt()
        val inches = (totalInches % 12).roundToDecimal(1)
        return Pair(feet, inches)
    }

    // Standard Formula: BMI = weight(kg) / (height(m))^2
    fun calculateBmi(weightKg: Double, heightCm: Double): Double {
        if (heightCm <= 0.0 || weightKg <= 0.0) return 0.0
        val heightMeters = heightCm / 100.0
        val rawBmi = weightKg / heightMeters.pow(2)
        return rawBmi.roundToDecimal(1)
    }

    // Category Evaluator
    fun getBmiCategory(bmi: Double): BmiCategory {
        return when {
            bmi < 18.5 -> BmiCategory.UNDERWEIGHT
            bmi in 18.5..24.9 -> BmiCategory.NORMAL
            bmi in 25.0..29.9 -> BmiCategory.OVERWEIGHT
            else -> BmiCategory.OBESE
        }
    }

    // Healthy Weight Range Calculation based on height
    fun getHealthyWeightRangeKg(heightCm: Double): Pair<Double, Double> {
        if (heightCm <= 0.0) return Pair(0.0, 0.0)
        val heightMeters = heightCm / 100.0
        val minKg = (18.5 * heightMeters.pow(2)).roundToDecimal(1)
        val maxKg = (24.9 * heightMeters.pow(2)).roundToDecimal(1)
        return Pair(minKg, maxKg)
    }

    private fun Double.roundToDecimal(decimals: Int): Double {
        var multiplier = 1.0
        repeat(decimals) { multiplier *= 10 }
        return (this * multiplier).roundToInt() / multiplier
    }
}