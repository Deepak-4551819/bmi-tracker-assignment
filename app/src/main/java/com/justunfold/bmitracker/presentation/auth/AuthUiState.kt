package com.justunfold.bmitracker.presentation.auth

import com.justunfold.bmitracker.domain.model.AuthUser

sealed interface AuthUiState {
    object Idle : AuthUiState
    object Loading : AuthUiState
    data class Authenticated(val user: AuthUser) : AuthUiState
    data class Error(val message: String) : AuthUiState
    data class ResetEmailSent(val message: String) : AuthUiState
}