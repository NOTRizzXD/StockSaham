package com.skripsi.stocksaham.domain.repository

import com.skripsi.stocksaham.data.model.StockData
import kotlinx.coroutines.flow.Flow

/**
 * Abstraction over remote (Firestore) + optional local cache for stock data and predictions.
 */
interface StockDataRepository {

    fun observeWatchlist(): Flow<List<String>>

    suspend fun addToWatchlist(symbol: String): Result<Unit>

    fun observePriceHistory(symbol: String): Flow<List<StockData>>

    /**
     * Observe latest 1–7 day predictions for a symbol.
     * The concrete implementation will map Firestore documents to a domain model.
     */
    fun observePredictions(symbol: String): Flow<List<Map<String, Any?>>>
}

