package com.justunfold.bmitracker.domain.model

import java.text.SimpleDateFormat
import java.util.*

data class WeightHistoryPoint(
    val id: String,
    val weightKg: Double,
    val bmiValue: Double,
    val timestamp: Long
) {
    val formattedDate: String
        get() = SimpleDateFormat("EEE, dd MMM", Locale.getDefault()).format(Date(timestamp))

    val dayLabel: String
        get() = SimpleDateFormat("EEE", Locale.getDefault()).format(Date(timestamp))
}