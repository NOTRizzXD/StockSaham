package com.skripsi.stocksaham.data.remote

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {
    @GET("v8/finance/chart/{symbol}")
    suspend fun getHistoricalChart(
        @Path("symbol") symbol: String,
        @Header("x-rapidapi-key") apiKey: String,
        @Header("x-rapidapi-host") apiHost: String,
        @Query("interval") interval: String = "1d",
        @Query("range") range: String = "2y"
    ): Response<HistoricalChartResponse>
}
