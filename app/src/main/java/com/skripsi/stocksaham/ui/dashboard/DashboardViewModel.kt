package com.skripsi.stocksaham.ui.dashboard

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skripsi.stocksaham.data.StockRepository
import kotlinx.coroutines.launch

data class StockListItem(
    val symbol: String,
    val name: String,
    val price: Double,
    val changePercent: Double
)

class DashboardViewModel(
    private val stockRepository: StockRepository
) : ViewModel() {

    private val _stockList = MutableLiveData<List<StockListItem>>(emptyList())
    val stockList: LiveData<List<StockListItem>> = _stockList

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    init {
        loadStocks()
    }

    fun loadStocks() {
        viewModelScope.launch {
            try {
                val symbols = listOf("BBCA.JK", "TLKM.JK", "ASII.JK", "GOTO.JK", "BBRI.JK")
                val items = symbols.map { sym ->
                    val data = runCatching { stockRepository.getHistoricalData(sym) }.getOrNull()
                    val lastClose: Double = data?.lastOrNull()?.close?.toDouble() ?: 0.0
                    val prevClose: Double = data?.dropLast(1)?.lastOrNull()?.close?.toDouble() ?: lastClose
                    val change = if (prevClose > 0) ((lastClose - prevClose) / prevClose) * 100 else 0.0
                    StockListItem(
                        symbol = sym,
                        name = sym.replace(".JK", ""),
                        price = lastClose,
                        changePercent = change
                    )
                }
                _stockList.postValue(items)
            } catch (e: Exception) {
                _error.postValue(e.message)
            }
        }
    }
}