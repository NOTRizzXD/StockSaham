package com.skripsi.stocksaham.data.remote

/**
 * Struktur minimal untuk memetakan respons chart dari yfapi.net.
 * Anda bisa menambah field lain jika diperlukan.
 */
data class HistoricalChartResponse(
    val chart: Chart?
) {
    data class Chart(
        val result: List<Result>?
    )

    data class Result(
        val timestamp: List<Long>?,
        val indicators: Indicators?
    )

    data class Indicators(
        val quote: List<Quote>?
    )

    data class Quote(
        val open: List<Double?>?,
        val high: List<Double?>?,
        val low: List<Double?>?,
        val close: List<Double?>?,
        val volume: List<Long?>?
    )
}

