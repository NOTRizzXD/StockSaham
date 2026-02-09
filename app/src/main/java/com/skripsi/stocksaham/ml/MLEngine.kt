package com.skripsi.stocksaham.ml

import android.content.Context

class MLEngine(context: Context, modelName: String) {

    fun runInference(input: Array<FloatArray>): Array<FloatArray> {
        // Placeholder output ketika TensorFlow Lite tidak digunakan.
        // Nantinya bisa diganti lagi saat model ML sudah siap.
        return arrayOf(floatArrayOf(0.0f))
    }

    fun close() {
        // no-op
    }
}