package com.justunfold.bmitracker.domain.model

import androidx.compose.ui.graphics.Color
import com.justunfold.bmitracker.utils.UnitConverter

data class BmiDetails(
    val bmiValue: Double,
    val category: String,
    val color: Color,
    val healthyWeightRangeMinKg: Double,
    val healthyWeightRangeMaxKg: Double
) {
    companion object {
        fun fromBmi(bmi: Double, heightCm: Double): BmiDetails {
            val categoryEnum = UnitConverter.getBmiCategory(bmi)
            val range = UnitConverter.getHealthyWeightRangeKg(heightCm)

            return BmiDetails(
                bmiValue = bmi,
                category = categoryEnum.title,
                color = categoryEnum.color,
                healthyWeightRangeMinKg = range.first,
                healthyWeightRangeMaxKg = range.second
            )
        }
    }
}