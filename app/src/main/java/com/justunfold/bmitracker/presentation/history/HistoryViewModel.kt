package com.justunfold.bmitracker.presentation.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.justunfold.bmitracker.domain.repository.UserProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HistoryViewModel(
    private val repository: UserProfileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<HistoryUiState>(HistoryUiState.Loading)
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    init {
        loadHistory()
    }

    fun loadHistory() = viewModelScope.launch {
        repository.getUserProfiles().collect { profiles ->
            if (profiles.isNotEmpty()) {
                val activeProfileId = profiles.first().id
                repository.get7DayWeightHistory(activeProfileId).collect { points ->
                    if (points.isNotEmpty()) {
                        val currentWeight = points.last().weightKg
                        val initialWeight = points.first().weightKg
                        val weightChange = currentWeight - initialWeight

                        _uiState.value = HistoryUiState.Success(
                            historyPoints = points,
                            currentWeightKg = currentWeight,
                            weightChangeKg = Math.round(weightChange * 10.0) / 10.0
                        )
                    } else {
                        _uiState.value = HistoryUiState.Empty
                    }
                }
            } else {
                _uiState.value = HistoryUiState.Empty
            }
        }
    }
}