package com.skripsi.stocksaham.data.firebase

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.skripsi.stocksaham.data.model.StockData
import com.skripsi.stocksaham.domain.repository.StockDataRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class FirestoreStockDataRepository(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) : StockDataRepository {

    private val usersCollection get() = firestore.collection("users")

    override fun observeWatchlist(): Flow<List<String>> = callbackFlow {
        val uid = auth.currentUser?.uid ?: run {
            trySend(emptyList())
            close()
            return@callbackFlow
        }
        val registration = usersCollection.document(uid)
            .addSnapshotListener { snapshot, _ ->
                val watchlist = snapshot?.get("watchlist") as? List<String> ?: emptyList()
                trySend(watchlist)
            }
        awaitClose { registration.remove() }
    }

    override suspend fun addToWatchlist(symbol: String): Result<Unit> = runCatching {
        val uid = auth.currentUser?.uid ?: error("User not logged in")
        val docRef = usersCollection.document(uid)
        firestore.runTransaction { tx ->
            val current = tx.get(docRef)
            val existing = current.get("watchlist") as? MutableList<String> ?: mutableListOf()
            if (!existing.contains(symbol)) {
                existing.add(symbol)
            }
            tx.set(docRef, mapOf("watchlist" to existing), com.google.firebase.firestore.SetOptions.merge())
        }.result
    }

    override fun observePriceHistory(symbol: String): Flow<List<StockData>> = callbackFlow {
        val registration = firestore.collection("price_history")
            .document(symbol)
            .collection("candles")
            .orderBy("timestamp")
            .addSnapshotListener { snapshot, _ ->
                val data = snapshot?.documents?.mapNotNull { doc ->
                    val close = doc.getDouble("close") ?: return@mapNotNull null
                    val ts = doc.getLong("timestamp") ?: return@mapNotNull null
                    StockData(
                        symbol = symbol,
                        close = close.toFloat(),
                        // You can extend this model later with open/high/low/volume if needed
                        timestamp = ts
                    )
                } ?: emptyList()
                trySend(data)
            }
        awaitClose { registration.remove() }
    }

    override fun observePredictions(symbol: String): Flow<List<Map<String, Any?>>> = callbackFlow {
        val registration = firestore.collection("predictions")
            .document(symbol)
            .collection("runs")
            .orderBy("createdAt")
            .addSnapshotListener { snapshot, _ ->
                val data = snapshot?.documents?.map { it.data ?: emptyMap() } ?: emptyList()
                trySend(data)
            }
        awaitClose { registration.remove() }
    }
}

