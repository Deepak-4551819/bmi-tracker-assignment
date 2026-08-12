package com.justunfold.bmitracker.domain.model

sealed interface AuthResult<out T> {
    data class Success<out T>(val data: T) : AuthResult<T>
    data class Error(val message: String) : AuthResult<Nothing>
    object Loading : AuthResult<Nothing>
}

data class AuthUser(
    val uid: String,
    val email: String?,
    val displayName: String?
)