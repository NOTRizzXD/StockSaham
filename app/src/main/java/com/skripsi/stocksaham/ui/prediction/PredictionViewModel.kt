package com.skripsi.stocksaham.ui.prediction

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skripsi.stocksaham.data.remote.MlApiClient
import com.skripsi.stocksaham.data.remote.PredictionRequest
import com.skripsi.stocksaham.data.remote.PredictionResponse
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers

class PredictionViewModel : ViewModel() {

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> = _loading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private val _predictions = MutableLiveData<List<PredictionResponse.DayPrediction>?>(null)
    val predictions: LiveData<List<PredictionResponse.DayPrediction>?> = _predictions

    fun predict(symbol: String, days: Int, model: String = "lstm") {
        if (days !in 1..7) return
        _loading.value = true
        _error.value = null
        _predictions.value = null
        viewModelScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    MlApiClient.predictionApi.predict(
                        PredictionRequest(symbol = symbol, days = days, model = model)
                    )
                }
                if (response.isSuccessful) {
                    val body = response.body()
                    _predictions.value = body?.predictions
                } else {
                    _error.value = response.message() ?: "Prediksi gagal"
                }
            } catch (e: Exception) {
                val msg = when {
                    e.message?.contains("Connection refused") == true ->
                        "Koneksi ditolak. Pastikan backend ML berjalan di komputer (python -m uvicorn app:app --host 0.0.0.0 --port 8000) dan HP satu WiFi dengan PC."
                    e.message?.contains("timeout") == true || e.message?.contains("timed out") == true ->
                        "Timeout. Backend lambat atau jaringan lemot. Coba lagi."
                    e.message?.contains("Unable to resolve host") == true || e.message?.contains("UnknownHost") == true ->
                        "IP komputer tidak terjangkau. Cek IP di MlApiClient.kt dan pastikan HP & PC satu WiFi."
                    else -> e.message ?: "Koneksi gagal. Pastikan ML backend berjalan di PC."
                }
                _error.value = msg
            } finally {
                _loading.value = false
            }
        }
    }

    fun clearError() {
        _error.value = null
    }
}
