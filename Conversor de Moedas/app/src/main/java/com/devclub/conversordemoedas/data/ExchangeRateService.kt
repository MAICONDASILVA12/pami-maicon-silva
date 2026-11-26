package com.devclub.conversordemoedas.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

data class ExchangeRatesResponse(
    val baseCode: String,
    val rates: Map<String, Double>,
    val lastUpdated: String
)

interface ExchangeRateProvider {
    suspend fun fetchRates(baseCurrency: String): Result<ExchangeRatesResponse>
}

/**
 * Fetches live exchange rates from ExchangeRate-API's free open endpoint.
 */
class OpenExchangeRateService : ExchangeRateProvider {

    override suspend fun fetchRates(baseCurrency: String): Result<ExchangeRatesResponse> =
        withContext(Dispatchers.IO) {
            var connection: HttpURLConnection? = null
            try {
                val url = URL("https://open.er-api.com/v6/latest/$baseCurrency")
                connection = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 10_000
                    readTimeout = 10_000
                    setRequestProperty("Accept", "application/json")
                }

                val responseCode = connection.responseCode
                if (responseCode != HttpURLConnection.HTTP_OK) {
                    return@withContext Result.failure(
                        IOException("Erro do servidor: HTTP $responseCode")
                    )
                }

                val body = connection.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(body)

                if (json.optString("result") != "success") {
                    val errorType = json.optString("error-type", "Erro desconhecido")
                    return@withContext Result.failure(
                        IOException("Falha na API de câmbio: $errorType")
                    )
                }

                val ratesObject = json.optJSONObject("rates")
                    ?: json.optJSONObject("conversion_rates")
                    ?: return@withContext Result.failure(
                        IOException("Resposta da API sem tabela de cotações.")
                    )

                val ratesMap = mutableMapOf<String, Double>()
                val keys = ratesObject.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    ratesMap[key] = ratesObject.getDouble(key)
                }

                val lastUpdated = json.optString("time_last_update_utc", "")
                Result.success(
                    ExchangeRatesResponse(
                        baseCode = json.optString("base_code", baseCurrency),
                        rates = ratesMap,
                        lastUpdated = lastUpdated
                    )
                )
            } catch (e: Exception) {
                Result.failure(e)
            } finally {
                connection?.disconnect()
            }
        }
}
