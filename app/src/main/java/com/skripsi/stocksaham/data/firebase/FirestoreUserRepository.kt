package com.skripsi.stocksaham.data.firebase

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await

class FirestoreUserRepository(
    private val firestore: FirebaseFirestore
) {

    suspend fun upsertUser(
        uid: String,
        email: String?,
        phone: String?,
        displayName: String?
    ): Result<Unit> = runCatching {
        val data = mutableMapOf<String, Any?>(
            "uid" to uid,
            "email" to email,
            "phone" to phone,
            "displayName" to displayName,
            "updatedAt" to System.currentTimeMillis()
        )
        firestore.collection("users")
            .document(uid)
            .set(data, SetOptions.merge())
            .await()
    }
}

