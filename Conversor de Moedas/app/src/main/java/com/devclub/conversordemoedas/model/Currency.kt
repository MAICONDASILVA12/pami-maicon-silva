package com.devclub.conversordemoedas.model

import java.text.NumberFormat
import java.util.Locale

/**
 * Represents a currency supported by the converter.
 */
data class Currency(
    val code: String,
    val name: String,
    val symbol: String,
    val flag: String
)

object SupportedCurrencies {
    val all: List<Currency> = listOf(
        Currency(code = "USD", name = "Dólar Americano", symbol = "$", flag = "\uD83C\uDDFA\uD83C\uDDF8"),
        Currency(code = "BRL", name = "Real Brasileiro", symbol = "R$", flag = "\uD83C\uDDE7\uD83C\uDDF7"),
        Currency(code = "EUR", name = "Euro", symbol = "€", flag = "\uD83C\uDDEA\uD83C\uDDFA"),
        Currency(code = "GBP", name = "Libra Esterlina", symbol = "£", flag = "\uD83C\uDDEC\uD83C\uDDE7"),
        Currency(code = "JPY", name = "Iene Japonês", symbol = "¥", flag = "\uD83C\uDDEF\uD83C\uDDF5"),
        Currency(code = "CAD", name = "Dólar Canadense", symbol = "C$", flag = "\uD83C\uDDE8\uD83C\uDDE6"),
        Currency(code = "AUD", name = "Dólar Australiano", symbol = "A$", flag = "\uD83C\uDDE6\uD83C\uDDFA"),
        Currency(code = "CHF", name = "Franco Suíço", symbol = "CHF", flag = "\uD83C\uDDE8\uD83C\uDDED"),
        Currency(code = "ARS", name = "Peso Argentino", symbol = "$", flag = "\uD83C\uDDE6\uD83C\uDDF7"),
        Currency(code = "CNY", name = "Yuan Chinês", symbol = "¥", flag = "\uD83C\uDDE8\uD83C\uDDF3")
    )

    val defaultFrom: Currency = all[0] // USD
    val defaultTo: Currency = all[1]   // BRL

    /**
     * Parses a user-entered numeric string accepting either '.' or ',' as decimal separator.
     */
    fun parseAmount(raw: String): Double? {
        val cleaned = raw.trim().replace(",", ".")
        if (cleaned.isEmpty()) return null
        val value = cleaned.toDoubleOrNull() ?: return null
        return if (value.isFinite() && value >= 0.0) value else null
    }

    /**
     * Formats an amount using Brazilian Portuguese number grouping and the currency symbol.
     */
    fun formatAmount(amount: Double, currency: Currency): String {
        val formatter = NumberFormat.getNumberInstance(Locale("pt", "BR")).apply {
            minimumFractionDigits = if (currency.code == "JPY") 0 else 2
            maximumFractionDigits = if (currency.code == "JPY") 0 else 2
        }
        return "${currency.symbol} ${formatter.format(amount)}"
    }

    /**
     * Formats a unit exchange rate with 4 decimal places.
     */
    fun formatRate(rate: Double): String {
        val formatter = NumberFormat.getNumberInstance(Locale("pt", "BR")).apply {
            minimumFractionDigits = 4
            maximumFractionDigits = 4
        }
        return formatter.format(rate)
    }
}
