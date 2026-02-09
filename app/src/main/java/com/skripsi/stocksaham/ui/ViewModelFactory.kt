package com.skripsi.stocksaham.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.functions.FirebaseFunctions
import com.skripsi.stocksaham.StockSahamApp
import com.skripsi.stocksaham.data.StockRepository
import com.skripsi.stocksaham.data.remote.ApiClient
import com.skripsi.stocksaham.ui.dashboard.DashboardViewModel

/**
 * Simple manual ViewModel factory wired to Firebase-based repositories and use cases.
 * This keeps the DI logic in one place until you migrate to Hilt.
 */
class ViewModelFactory(
    private val app: StockSahamApp
) : ViewModelProvider.Factory {

    private val auth: FirebaseAuth by lazy { app.auth }
    private val firestore: FirebaseFirestore by lazy { app.firestore }
    private val functions: FirebaseFunctions by lazy { app.functions }
    private val apiService by lazy { ApiClient.create() }


    private val stockRepository: StockRepository by lazy {
        StockRepository(apiService, firestore)
    }

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DashboardViewModel::class.java)) {
            return DashboardViewModel(
                stockRepository = stockRepository
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}