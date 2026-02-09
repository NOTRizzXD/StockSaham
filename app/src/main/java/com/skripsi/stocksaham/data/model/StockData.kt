package com.skripsi.stocksaham.data.model

data class StockData(
    val symbol: String,
    val timestamp: Long,
    val close: Float
)
