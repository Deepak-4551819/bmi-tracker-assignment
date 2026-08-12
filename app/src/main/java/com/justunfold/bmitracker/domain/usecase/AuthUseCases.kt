package com.justunfold.bmitracker.domain.usecase

import com.justunfold.bmitracker.domain.repository.AuthRepository

class SignInWithEmailUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(email: String, password: String) =
        repository.signInWithEmail(email, password)
}

class SignUpWithEmailUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(email: String, password: String) =
        repository.signUpWithEmail(email, password)
}

class SignInWithGoogleUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(idToken: String) =
        repository.signInWithGoogleCredential(idToken)
}

class SendPasswordResetUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(email: String) =
        repository.sendPasswordReset(email)
}

class GetAuthStateUseCase(private val repository: AuthRepository) {
    operator fun invoke() = repository.authState
}