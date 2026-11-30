package com.silver.calculator.currency

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class CachedExchangeRates(
    val baseCode: String,
    val updatedAtMillis: Long,
    val fetchedAtMillis: Long,
    val rates: Map<String, Double>
) {
    fun isOutdated(nowMillis: Long = System.currentTimeMillis()): Boolean {
        val twentyFourHoursMs = 24L * 60L * 60L * 1000L
        return (nowMillis - fetchedAtMillis) > twentyFourHoursMs
    }
}

sealed class RateFetchResult {
    data class Live(val data: CachedExchangeRates) : RateFetchResult()
    data class CachedOffline(val data: CachedExchangeRates, val reason: String) : RateFetchResult()
    data class Failure(val message: String) : RateFetchResult()
}

class ExchangeRateRepository(private val context: Context) {

    companion object {
        // Free, HTTPS, no-API-key endpoint from ExchangeRate-API Open Access
        private const val API_URL = "https://open.er-api.com/v6/latest/USD"
        private const val PREFS_NAME = "silver_currency_cache"
        private const val KEY_RAW_JSON = "raw_json"
        private const val KEY_FETCHED_AT = "fetched_at_ms"
    }

    private val prefs by lazy {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun loadCached(): CachedExchangeRates? {
        val raw = prefs.getString(KEY_RAW_JSON, null) ?: return null
        val fetchedAt = prefs.getLong(KEY_FETCHED_AT, 0L)
        return runCatching { parseApiJson(raw, fetchedAt) }.getOrNull()
    }

    fun isNetworkAvailable(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    suspend fun fetchLatestRates(): RateFetchResult = withContext(Dispatchers.IO) {
        val cached = loadCached()
        if (!isNetworkAvailable()) {
            return@withContext if (cached != null) {
                RateFetchResult.CachedOffline(
                    data = cached,
                    reason = "No internet connection. Showing cached rates."
                )
            } else {
                RateFetchResult.Failure(
                    "Internet connection is unavailable and no cached rates are saved yet."
                )
            }
        }

        var conn: HttpURLConnection? = null
        try {
            val url = URL(API_URL)
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10_000
                readTimeout = 10_000
                setRequestProperty("Accept", "application/json")
                setRequestProperty("User-Agent", "SilverCalculator/1.1.0 (Android)")
            }

            val status = conn.responseCode
            if (status !in 200..299) {
                throw IllegalStateException("Exchange rate service returned HTTP $status")
            }

            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val now = System.currentTimeMillis()
            val parsed = parseApiJson(body, now)

            prefs.edit()
                .putString(KEY_RAW_JSON, body)
                .putLong(KEY_FETCHED_AT, now)
                .apply()

            RateFetchResult.Live(parsed)
        } catch (e: Exception) {
            if (cached != null) {
                RateFetchResult.CachedOffline(
                    data = cached,
                    reason = "Unable to reach exchange rate service (${e.message ?: "network error"}). Showing cached rates."
                )
            } else {
                RateFetchResult.Failure(
                    "Could not load exchange rates: ${e.message ?: "network error"}."
                )
            }
        } finally {
            conn?.disconnect()
        }
    }

    private fun parseApiJson(rawJson: String, fetchedAtMillis: Long): CachedExchangeRates {
        val root = JSONObject(rawJson)
        val result = root.optString("result", "")
        if (result != "success") {
            val errorType = root.optString("error-type", "unknown error")
            throw IllegalStateException("API error: $errorType")
        }

        val baseCode = root.optString("base_code", "USD")
        val updatedUnixSec = root.optLong("time_last_update_unix", fetchedAtMillis / 1000L)
        val ratesObj = root.getJSONObject("rates")

        val rates = HashMap<String, Double>(ratesObj.length())
        val keys = ratesObj.keys()
        while (keys.hasNext()) {
            val code = keys.next()
            val value = ratesObj.optDouble(code, Double.NaN)
            if (!value.isNaN() && value > 0.0) {
                rates[code.uppercase()] = value
            }
        }

        if (rates.isEmpty()) {
            throw IllegalStateException("Exchange rate response contained no valid rates")
        }

        return CachedExchangeRates(
            baseCode = baseCode.uppercase(),
            updatedAtMillis = updatedUnixSec * 1000L,
            fetchedAtMillis = fetchedAtMillis,
            rates = rates
        )
    }
}
