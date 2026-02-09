package com.skripsi.stocksaham

import android.app.Application
import com.google.firebase.FirebaseApp
import com.skripsi.stocksaham.data.remote.MlApiClient
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.functions.FirebaseFunctions
import com.google.firebase.storage.FirebaseStorage

class StockSahamApp : Application() {

    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
        MlApiClient.init(this)
    }

    /**
     * Simple service locator for Firebase instances.
     * Later you can replace this with a proper DI framework (Hilt/Koin).
     */
    val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    val firestore: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }
    val storage: FirebaseStorage by lazy { FirebaseStorage.getInstance() }
    val functions: FirebaseFunctions by lazy { FirebaseFunctions.getInstance() }
}

