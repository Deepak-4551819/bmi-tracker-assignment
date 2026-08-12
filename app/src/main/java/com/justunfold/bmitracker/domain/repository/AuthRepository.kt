package com.justunfold.bmitracker.domain.repository

import com.justunfold.bmitracker.domain.model.AuthResult
import com.justunfold.bmitracker.domain.model.AuthUser
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val currentUser: AuthUser?
    val authState: Flow<AuthUser?>

    suspend fun signInWithEmail(email: String, password: String): AuthResult<AuthUser>
    suspend fun signUpWithEmail(email: String, password: String): AuthResult<AuthUser>
    suspend fun signInWithGoogleCredential(idToken: String): AuthResult<AuthUser>
    suspend fun sendPasswordReset(email: String): AuthResult<Unit>
    suspend fun signOut()
}