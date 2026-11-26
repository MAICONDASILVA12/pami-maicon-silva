package com.devclub.conversordemoedas.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devclub.conversordemoedas.data.ExchangeRateProvider
import com.devclub.conversordemoedas.data.ExchangeRatesResponse
import com.devclub.conversordemoedas.data.OpenExchangeRateService
import com.devclub.conversordemoedas.model.Currency
import com.devclub.conversordemoedas.model.SupportedCurrencies
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CurrencyUiState(
    val amountInput: String = "1",
    val fromCurrency: Currency = SupportedCurrencies.defaultFrom,
    val toCurrency: Currency = SupportedCurrencies.defaultTo,
    val convertedAmount: Double? = null,
    val exchangeRate: Double? = null,
    val lastUpdated: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class CurrencyViewModel(
    private val rateProvider: ExchangeRateProvider = OpenExchangeRateService()
) : ViewModel() {

    private val _uiState = MutableStateFlow(CurrencyUiState())
    val uiState: StateFlow<CurrencyUiState> = _uiState.asStateFlow()

    private val cachedRates = mutableMapOf<String, ExchangeRatesResponse>()

    init {
        convert(forceRefresh = false)
    }

    fun onAmountChange(newValue: String) {
        // Allow digits and at most one decimal separator ('.' or ',')
        val filtered = sanitizeDecimalInput(newValue)
        _uiState.update { it.copy(amountInput = filtered, errorMessage = null) }
        recalculateFromCacheIfPossible()
    }

    fun onFromCurrencyChange(currency: Currency) {
        if (currency == _uiState.value.fromCurrency) return
        _uiState.update { it.copy(fromCurrency = currency, errorMessage = null) }
        convert(forceRefresh = false)
    }

    fun onToCurrencyChange(currency: Currency) {
        if (currency == _uiState.value.toCurrency) return
        _uiState.update { it.copy(toCurrency = currency, errorMessage = null) }
        recalculateFromCacheIfPossible()
    }

    fun swapCurrencies() {
        val current = _uiState.value
        _uiState.update {
            it.copy(
                fromCurrency = current.toCurrency,
                toCurrency = current.fromCurrency,
                errorMessage = null
            )
        }
        convert(forceRefresh = false)
    }

    fun convert(forceRefresh: Boolean = true) {
        val state = _uiState.value
        val amount = SupportedCurrencies.parseAmount(state.amountInput)
        if (amount == null) {
            _uiState.update {
                it.copy(
                    convertedAmount = null,
                    errorMessage = "Digite um valor numérico válido."
                )
            }
            return
        }

        if (state.fromCurrency.code == state.toCurrency.code) {
            _uiState.update {
                it.copy(
                    convertedAmount = amount,
                    exchangeRate = 1.0,
                    isLoading = false,
                    errorMessage = null
                )
            }
            return
        }

        val cached = if (!forceRefresh) cachedRates[state.fromCurrency.code] else null
        if (cached != null) {
            applyRates(amount, state.toCurrency.code, cached)
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = rateProvider.fetchRates(state.fromCurrency.code)
            result.fold(
                onSuccess = { response ->
                    cachedRates[state.fromCurrency.code] = response
                    val latestAmount = SupportedCurrencies.parseAmount(_uiState.value.amountInput)
                    if (latestAmount != null) {
                        applyRates(latestAmount, _uiState.value.toCurrency.code, response)
                    } else {
                        _uiState.update { it.copy(isLoading = false) }
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message
                                ?: "Não foi possível obter a cotação. Verifique sua conexão."
                        )
                    }
                }
            )
        }
    }

    private fun recalculateFromCacheIfPossible() {
        val state = _uiState.value
        val amount = SupportedCurrencies.parseAmount(state.amountInput)
        if (amount == null) {
            _uiState.update { it.copy(convertedAmount = null) }
            return
        }
        if (state.fromCurrency.code == state.toCurrency.code) {
            _uiState.update {
                it.copy(convertedAmount = amount, exchangeRate = 1.0, errorMessage = null)
            }
            return
        }
        val cached = cachedRates[state.fromCurrency.code]
        if (cached != null) {
            applyRates(amount, state.toCurrency.code, cached)
        } else {
            convert(forceRefresh = false)
        }
    }

    private fun applyRates(
        amount: Double,
        targetCode: String,
        response: ExchangeRatesResponse
    ) {
        val rate = response.rates[targetCode]
        if (rate == null) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    convertedAmount = null,
                    errorMessage = "Cotação indisponível para $targetCode."
                )
            }
            return
        }
        _uiState.update {
            it.copy(
                convertedAmount = amount * rate,
                exchangeRate = rate,
                lastUpdated = response.lastUpdated,
                isLoading = false,
                errorMessage = null
            )
        }
    }

    private fun sanitizeDecimalInput(input: String): String {
        val sb = StringBuilder()
        var hasSeparator = false
        for (ch in input) {
            if (ch.isDigit()) {
                sb.append(ch)
            } else if ((ch == '.' || ch == ',') && !hasSeparator) {
                if (sb.isEmpty()) sb.append('0')
                sb.append(ch)
                hasSeparator = true
            }
        }
        return sb.toString()
    }
}
