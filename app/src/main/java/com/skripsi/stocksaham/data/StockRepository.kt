package com.skripsi.stocksaham.data

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.skripsi.stocksaham.data.model.StockData
import com.skripsi.stocksaham.data.remote.ApiService
import com.skripsi.stocksaham.data.remote.HistoricalChartResponse
import kotlinx.coroutines.tasks.await

/**
 * Repository yang bertanggung jawab mengambil data harga dari yfapi.net
 * dan (opsional) menyimpannya ke Firestore.
 */
class StockRepository(
    private val apiService: ApiService,
    private val firestore: FirebaseFirestore
    ) {

    companion object {
        // TODO: pindahkan ke backend jika sudah ada server/Cloud Functions.
        private const val API_KEY = "5622c441fdmsh252200626f0d7a3p1ef5eejsn098bf6a1b64e"
        private const val API_HOST = "yfapi.net"
    }

    /**
     * Mengambil data historis dari API dan memetakan ke list StockData.
     * Tidak menyentuh Firestore.
     */
    suspend fun getHistoricalData(symbol: String): List<StockData> {
        val response = apiService.getHistoricalChart(symbol, API_KEY, API_HOST)
        if (!response.isSuccessful) {
            error("API error: ${response.code()} ${response.message()}")
        }
        val body = response.body() ?: error("Empty body")
        return mapChartToStockData(symbol, body)
    }

    /**
     * Mengambil data historis lalu menyimpannya ke koleksi
     * price_history/{symbol}/candles di Firestore.
     */
    suspend fun refreshPriceHistoryToFirestore(symbol: String) {
        val data = getHistoricalData(symbol)
        val batch = firestore.batch()
        val colRef = firestore.collection("price_history")
            .document(symbol)
            .collection("candles")

        data.forEach { candle ->
            val docRef = colRef.document()
            batch.set(
                docRef,
                mapOf(
                    "symbol" to symbol,
                    "close" to candle.close,
                    "timestamp" to candle.timestamp
                ),
                SetOptions.merge()
            )
        }
        batch.commit().await()
    }

    private fun mapChartToStockData(
        symbol: String,
        body: HistoricalChartResponse
    ): List<StockData> {
        val result = body.chart?.result?.firstOrNull() ?: return emptyList()
        val timestamps = result.timestamp ?: return emptyList()
        val quote = result.indicators?.quote?.firstOrNull() ?: return emptyList()

        val closes = quote.close ?: emptyList()

        return timestamps.mapIndexedNotNull { index, ts ->
            val close = closes.getOrNull(index) ?: return@mapIndexedNotNull null
            StockData(
                symbol = symbol,
                close = close.toFloat(),
                timestamp = ts
            )
        }
    }
}
