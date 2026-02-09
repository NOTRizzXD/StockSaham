package com.skripsi.stocksaham.data.remote

import com.google.gson.annotations.SerializedName

data class PredictionResponse(
    @SerializedName("symbol") val symbol: String,
    @SerializedName("predictions") val predictions: List<DayPrediction>
) {
    data class DayPrediction(
        @SerializedName("day") val day: Int,
        @SerializedName("price") val price: Double
    )
}
