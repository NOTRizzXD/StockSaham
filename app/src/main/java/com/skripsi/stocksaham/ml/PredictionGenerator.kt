package com.skripsi.stocksaham.ml

class PredictionGenerator {

    // This will be used to process the model's output
    fun getPredictions(modelOutput: Array<FloatArray>): List<Float> {
        // Placeholder implementation
        return modelOutput.first().toList()
    }
}