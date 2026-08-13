package com.justunfold.bmitracker.presentation.history

import com.justunfold.bmitracker.domain.model.WeightHistoryPoint

sealed interface HistoryUiState {
    object Loading : HistoryUiState
    object Empty : HistoryUiState
    data class Success(
        val historyPoints: List<WeightHistoryPoint>,
        val currentWeightKg: Double,
        val weightChangeKg: Double
    ) : HistoryUiState
}