package com.skripsi.stocksaham.data.remote

import com.google.gson.annotations.SerializedName

data class PredictionRequest(
    @SerializedName("symbol") val symbol: String,
    @SerializedName("days") val days: Int,
    @SerializedName("model") val model: String = "lstm"
)
