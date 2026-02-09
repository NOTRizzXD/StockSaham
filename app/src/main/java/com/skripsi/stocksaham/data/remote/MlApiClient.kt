package com.skripsi.stocksaham.data.remote

import android.content.Context
import com.skripsi.stocksaham.data.MlBackendPreferences
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Retrofit client untuk backend ML (FastAPI).
 * URL diambil dari MlBackendPreferences (default atau yang diatur di Profile).
 * Tanpa perlu atur IP di kode: default sudah diset, atau atur sekali di Profile.
 */
object MlApiClient {

    private var appContext: Context? = null

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    /** Panggil setelah user mengubah URL backend di Profile. */
    fun resetClient() {
        _predictionApi = null
    }

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private var _predictionApi: PredictionApiService? = null

    val predictionApi: PredictionApiService
        get() {
            _predictionApi?.let { return it }
            val ctx = appContext ?: throw IllegalStateException("Panggil MlApiClient.init(context) dulu (mis. di Application.onCreate)")
            val baseUrl = MlBackendPreferences(ctx).getEffectiveBaseUrl()
            if (baseUrl.isBlank()) throw IllegalStateException("URL backend ML belum diatur. Atur di Profile.")
            val api = Retrofit.Builder()
                .baseUrl(if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/")
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(PredictionApiService::class.java)
            _predictionApi = api
            return api
        }
}
