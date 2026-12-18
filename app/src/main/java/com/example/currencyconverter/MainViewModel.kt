package com.example.currencyconverter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.currencyconverter.data.CurrencyRepository
import com.example.currencyconverter.data.local.CurrencyEntity
import com.example.currencyconverter.data.local.HistoryEntity
import com.example.currencyconverter.data.local.ExchangeRateEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.DecimalFormat

data class ConverterUiState(
    val from: String = "USD",
    val to: String = "INR",
    val amount: String = "1",
    val result: String = "—",
    val rateText: String = "Loading rates…",
    val rateDate: String = "",
    val offline: Boolean = false,
    val loading: Boolean = false,
    val message: String? = null
)

class MainViewModel(private val repository: CurrencyRepository) : ViewModel() {
    private val _state = MutableStateFlow(ConverterUiState())
    val state: StateFlow<ConverterUiState> = _state.asStateFlow()

    val currencies = repository.currencies.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList()
    )
    val history = repository.history.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList()
    )

    init {
        refreshAll()
    }

    fun setAmount(value: String) {
        if (value.isEmpty() || value.matches(Regex("^\\d*\\.?\\d*$"))) {
            _state.value = _state.value.copy(amount = value)
            convert(save = false)
        }
    }

    fun setFrom(code: String) {
        _state.value = _state.value.copy(from = code)
        convert(save = false)
    }

    fun setTo(code: String) {
        _state.value = _state.value.copy(to = code)
        convert(save = false)
    }

    fun swap() {
        val s = _state.value
        _state.value = s.copy(from = s.to, to = s.from)
        convert(save = false)
    }

    fun refreshAll() {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, message = null)
            try {
                repository.refreshCurrencies()
                repository.refreshRates(_state.value.from)
                _state.value = _state.value.copy(offline = false)
                convert(save = false)
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    offline = true,
                    message = "Showing saved rates. Connect to the internet to refresh."
                )
                convert(save = false)
            } finally {
                _state.value = _state.value.copy(loading = false)
            }
        }
    }

    fun convert(save: Boolean) {
        viewModelScope.launch {
            val s = _state.value
            val amount = s.amount.toDoubleOrNull() ?: return@launch
            if (amount < 0) return@launch
            try {
                val (value, rateEntity) = repository.convert(s.from, s.to, amount)
                val rate = rateEntity?.rate ?: 1.0
                val formatter = DecimalFormat("#,##0.00####")
                _state.value = _state.value.copy(
                    result = formatter.format(value),
                    rateText = "1 ${s.from} = ${formatter.format(rate)} ${s.to}",
                    rateDate = rateEntity?.rateDate ?: "Same currency",
                    offline = rateEntity != null &&
                        System.currentTimeMillis() - rateEntity.fetchedAt > 20 * 60 * 60 * 1000L,
                    message = null
                )
                if (save) repository.saveConversion(s.from, s.to, amount, value, rate)
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    result = "Unavailable",
                    message = "No rate saved yet. Connect to the internet and refresh."
                )
            }
        }
    }

    fun saveConversion() = convert(save = true)
}
