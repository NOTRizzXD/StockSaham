package com.skripsi.stocksaham.data.firebase

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.skripsi.stocksaham.domain.repository.AuthRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseAuthRepository(
    private val firebaseAuth: FirebaseAuth
) : AuthRepository {

    override val currentUser: FirebaseUser?
        get() = firebaseAuth.currentUser

    override fun observeAuthState(): Flow<FirebaseUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            trySend(auth.currentUser)
        }
        firebaseAuth.addAuthStateListener(listener)
        awaitClose { firebaseAuth.removeAuthStateListener(listener) }
    }

    override suspend fun registerWithEmail(email: String, password: String): Result<FirebaseUser> =
        runCatching {
            val result = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
            result.user ?: error("User is null after registration")
        }

    override suspend fun loginWithEmail(email: String, password: String): Result<FirebaseUser> =
        runCatching {
            val result = firebaseAuth.signInWithEmailAndPassword(email, password).await()
            result.user ?: error("User is null after login")
        }

    override suspend fun sendPasswordReset(email: String): Result<Unit> =
        runCatching {
            firebaseAuth.sendPasswordResetEmail(email).await()
        }

    override suspend fun logout() {
        firebaseAuth.signOut()
    }
}

