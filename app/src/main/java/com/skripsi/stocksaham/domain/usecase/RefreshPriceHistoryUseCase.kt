package com.skripsi.stocksaham.domain.usecase

import com.skripsi.stocksaham.data.firebase.CloudFunctionsClient

class RefreshPriceHistoryUseCase(
    private val cloudFunctionsClient: CloudFunctionsClient
) {

    suspend operator fun invoke(symbol: String): Result<Unit> {
        return cloudFunctionsClient.refreshPriceHistory(symbol)
    }
}

