package com.skripsi.stocksaham.domain.repository

import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.Flow

interface AuthRepository {

    val currentUser: FirebaseUser?

    fun observeAuthState(): Flow<FirebaseUser?>

    suspend fun registerWithEmail(email: String, password: String): Result<FirebaseUser>

    suspend fun loginWithEmail(email: String, password: String): Result<FirebaseUser>

    suspend fun sendPasswordReset(email: String): Result<Unit>

    suspend fun logout()
}

