package com.devclub.conversordemoedas

import com.devclub.conversordemoedas.data.ExchangeRateProvider
import com.devclub.conversordemoedas.data.ExchangeRatesResponse
import com.devclub.conversordemoedas.model.SupportedCurrencies
import com.devclub.conversordemoedas.ui.CurrencyViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

private class FakeExchangeRateProvider : ExchangeRateProvider {
    override suspend fun fetchRates(baseCurrency: String): Result<ExchangeRatesResponse> {
        val rates = when (baseCurrency) {
            "USD" -> mapOf("USD" to 1.0, "BRL" to 5.5, "EUR" to 0.92)
            "BRL" -> mapOf("BRL" to 1.0, "USD" to 0.1818, "EUR" to 0.167)
            else -> mapOf(baseCurrency to 1.0)
        }
        return Result.success(
            ExchangeRatesResponse(
                baseCode = baseCurrency,
                rates = rates,
                lastUpdated = "Fri, 13 Nov 2026 12:00:00 +0000"
            )
        )
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class CurrencyConverterTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun parseAmount_handlesCommaAndDot() {
        assertEquals(10.5, SupportedCurrencies.parseAmount("10,5") ?: 0.0, 0.0001)
        assertEquals(10.5, SupportedCurrencies.parseAmount("10.5") ?: 0.0, 0.0001)
        assertNull(SupportedCurrencies.parseAmount(""))
        assertNull(SupportedCurrencies.parseAmount("abc"))
    }

    @Test
    fun viewModel_convertsUsdToBrl() = runTest {
        val viewModel = CurrencyViewModel(FakeExchangeRateProvider())
        advanceUntilIdle()

        viewModel.onAmountChange("10")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNotNull(state.convertedAmount)
        assertEquals(55.0, state.convertedAmount ?: 0.0, 0.0001)
        assertEquals(5.5, state.exchangeRate ?: 0.0, 0.0001)
    }

    @Test
    fun viewModel_swapCurrenciesUpdatesConversion() = runTest {
        val viewModel = CurrencyViewModel(FakeExchangeRateProvider())
        advanceUntilIdle()

        viewModel.onAmountChange("100")
        viewModel.swapCurrencies()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("BRL", state.fromCurrency.code)
        assertEquals("USD", state.toCurrency.code)
        assertEquals(18.18, state.convertedAmount ?: 0.0, 0.01)
    }
}
