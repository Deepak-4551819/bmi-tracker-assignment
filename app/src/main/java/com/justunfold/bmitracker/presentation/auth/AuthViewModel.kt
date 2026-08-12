package com.justunfold.bmitracker.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.justunfold.bmitracker.domain.model.AuthResult
import com.justunfold.bmitracker.domain.usecase.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(
    private val signInWithEmailUseCase: SignInWithEmailUseCase,
    private val signUpWithEmailUseCase: SignUpWithEmailUseCase,
    private val signInWithGoogleUseCase: SignInWithGoogleUseCase,
    private val sendPasswordResetUseCase: SendPasswordResetUseCase,
    getAuthStateUseCase: GetAuthStateUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            getAuthStateUseCase().collect { user ->
                if (user != null) {
                    _uiState.value = AuthUiState.Authenticated(user)
                }
            }
        }
    }

    fun signInWithEmail(email: String, pass: String) = viewModelScope.launch {
        if (email.isBlank() || pass.isBlank()) {
            _uiState.value = AuthUiState.Error("Please enter email and password.")
            return@launch
        }
        _uiState.value = AuthUiState.Loading
        when (val res = signInWithEmailUseCase(email.trim(), pass)) {
            is AuthResult.Success -> _uiState.value = AuthUiState.Authenticated(res.data)
            is AuthResult.Error -> _uiState.value = AuthUiState.Error(res.message)
            AuthResult.Loading -> _uiState.value = AuthUiState.Loading
        }
    }

    fun signUpWithEmail(email: String, pass: String) = viewModelScope.launch {
        if (email.isBlank() || pass.isBlank()) {
            _uiState.value = AuthUiState.Error("Please enter valid credentials.")
            return@launch
        }
        _uiState.value = AuthUiState.Loading
        when (val res = signUpWithEmailUseCase(email.trim(), pass)) {
            is AuthResult.Success -> _uiState.value = AuthUiState.Authenticated(res.data)
            is AuthResult.Error -> _uiState.value = AuthUiState.Error(res.message)
            AuthResult.Loading -> _uiState.value = AuthUiState.Loading
        }
    }

    fun signInWithGoogleToken(idToken: String) = viewModelScope.launch {
        _uiState.value = AuthUiState.Loading
        when (val res = signInWithGoogleUseCase(idToken)) {
            is AuthResult.Success -> _uiState.value = AuthUiState.Authenticated(res.data)
            is AuthResult.Error -> _uiState.value = AuthUiState.Error(res.message)
            AuthResult.Loading -> _uiState.value = AuthUiState.Loading
        }
    }

    fun sendPasswordReset(email: String) = viewModelScope.launch {
        if (email.isBlank()) {
            _uiState.value = AuthUiState.Error("Enter email to reset password.")
            return@launch
        }
        _uiState.value = AuthUiState.Loading
        when (val res = sendPasswordResetUseCase(email.trim())) {
            is AuthResult.Success -> _uiState.value = AuthUiState.ResetEmailSent("Password reset email sent!")
            is AuthResult.Error -> _uiState.value = AuthUiState.Error(res.message)
            AuthResult.Loading -> _uiState.value = AuthUiState.Loading
        }
    }

    fun resetState() {
        _uiState.value = AuthUiState.Idle
    }
}