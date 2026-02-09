package com.skripsi.stocksaham.domain.usecase

import com.skripsi.stocksaham.data.firebase.CloudFunctionsClient

class GenerateReportUseCase(
    private val cloudFunctionsClient: CloudFunctionsClient
) {

    suspend operator fun invoke(symbol: String): Result<Unit> {
        return cloudFunctionsClient.generateReport(symbol)
    }
}

