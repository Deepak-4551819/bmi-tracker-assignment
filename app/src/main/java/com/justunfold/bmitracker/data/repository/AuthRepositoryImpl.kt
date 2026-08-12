package com.justunfold.bmitracker.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.justunfold.bmitracker.domain.model.AuthResult
import com.justunfold.bmitracker.domain.model.AuthUser
import com.justunfold.bmitracker.domain.repository.AuthRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class AuthRepositoryImpl(
    private val firebaseAuth: FirebaseAuth
) : AuthRepository {

    override val currentUser: AuthUser?
        get() = firebaseAuth.currentUser?.let {
            AuthUser(it.uid, it.email, it.displayName)
        }

    override val authState: Flow<AuthUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            trySend(auth.currentUser?.let { AuthUser(it.uid, it.email, it.displayName) })
        }
        firebaseAuth.addAuthStateListener(listener)
        awaitClose { firebaseAuth.removeAuthStateListener(listener) }
    }

    override suspend fun signInWithEmail(email: String, password: String): AuthResult<AuthUser> {
        return try {
            val result = firebaseAuth.signInWithEmailAndPassword(email, password).await()
            val user = result.user?.let { AuthUser(it.uid, it.email, it.displayName) }
            if (user != null) AuthResult.Success(user) else AuthResult.Error("Authentication failed.")
        } catch (e: Exception) {
            AuthResult.Error(e.localizedMessage ?: "Sign in failed.")
        }
    }

    override suspend fun signUpWithEmail(email: String, password: String): AuthResult<AuthUser> {
        return try {
            val result = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
            val user = result.user?.let { AuthUser(it.uid, it.email, it.displayName) }
            if (user != null) AuthResult.Success(user) else AuthResult.Error("Registration failed.")
        } catch (e: Exception) {
            AuthResult.Error(e.localizedMessage ?: "Registration failed.")
        }
    }

    override suspend fun signInWithGoogleCredential(idToken: String): AuthResult<AuthUser> {
        return try {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            val result = firebaseAuth.signInWithCredential(credential).await()
            val user = result.user?.let { AuthUser(it.uid, it.email, it.displayName) }
            if (user != null) AuthResult.Success(user) else AuthResult.Error("Google sign in failed.")
        } catch (e: Exception) {
            AuthResult.Error(e.localizedMessage ?: "Google sign in failed.")
        }
    }

    override suspend fun sendPasswordReset(email: String): AuthResult<Unit> {
        return try {
            firebaseAuth.sendPasswordResetEmail(email).await()
            AuthResult.Success(Unit)
        } catch (e: Exception) {
            AuthResult.Error(e.localizedMessage ?: "Failed to send reset email.")
        }
    }

    override suspend fun signOut() {
        firebaseAuth.signOut()
    }
}