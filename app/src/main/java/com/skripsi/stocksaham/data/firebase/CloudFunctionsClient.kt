package com.skripsi.stocksaham.data.firebase

import com.google.firebase.functions.FirebaseFunctions
import kotlinx.coroutines.tasks.await

/**
 * Thin wrapper for Cloud Functions calls used by the app.
 * Concrete function names must match those deployed in your Firebase project.
 */
class CloudFunctionsClient(
    private val functions: FirebaseFunctions
) {

    suspend fun refreshPriceHistory(symbol: String): Result<Unit> =
        callSimple("dataFetcher", mapOf("symbol" to symbol))

    suspend fun trainModelForSymbol(symbol: String): Result<Unit> =
        callSimple("trainingPipeline", mapOf("symbol" to symbol))

    suspend fun generatePrediction(symbol: String): Result<Unit> =
        callSimple("predictionGenerator", mapOf("symbol" to symbol))

    suspend fun generateReport(symbol: String): Result<Unit> =
        callSimple("reportSystem", mapOf("symbol" to symbol))

    private suspend fun callSimple(
        name: String,
        data: Map<String, Any?>
    ): Result<Unit> = runCatching {
        functions
            .getHttpsCallable(name)
            .call(data)
            .await()
        Unit
    }
}

