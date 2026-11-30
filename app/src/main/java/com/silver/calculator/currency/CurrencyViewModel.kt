package com.silver.calculator.currency

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ConversionHistoryItem(
    val amount: String,
    val fromCode: String,
    val result: String,
    val toCode: String,
    val unitRateText: String,
    val timestampMs: Long = System.currentTimeMillis()
)

data class CurrencyUiState(
    val amountText: String = "100",
    val fromCode: String = "USD",
    val toCode: String = "EUR",
    val convertedResult: String = "",
    val unitRateText: String = "",
    val lastUpdatedText: String = "",
    val statusBanner: String? = null,
    val isOutdatedBanner: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val availableCodes: Set<String> = emptySet(),
    val searchQuery: String = "",
    val pickingForSource: Boolean? = null,
    val history: List<ConversionHistoryItem> = emptyList()
)

class CurrencyViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ExchangeRateRepository(application.applicationContext)
    private var currentRates: Map<String, Double> = emptyMap()

    private val _uiState = MutableStateFlow(CurrencyUiState())
    val uiState: StateFlow<CurrencyUiState> = _uiState.asStateFlow()

    init {
        val cached = repository.loadCached()
        if (cached != null) {
            currentRates = cached.rates
            _uiState.update { state ->
                val outdated = cached.isOutdated()
                recalculate(
                    state.copy(
                        availableCodes = cached.rates.keys,
                        lastUpdatedText = formatTimestamp(cached.updatedAtMillis),
                        statusBanner = if (outdated) {
                            "Cached rates from ${formatTimestamp(cached.updatedAtMillis)} may be outdated. Refresh when online."
                        } else {
                            null
                        },
                        isOutdatedBanner = outdated
                    )
                )
            }
        }
        refreshRates()
    }

    fun refreshRates() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = repository.fetchLatestRates()) {
                is RateFetchResult.Live -> {
                    currentRates = res.data.rates
                    _uiState.update { state ->
                        recalculate(
                            state.copy(
                                isLoading = false,
                                availableCodes = res.data.rates.keys,
                                lastUpdatedText = formatTimestamp(res.data.updatedAtMillis),
                                statusBanner = null,
                                isOutdatedBanner = false,
                                errorMessage = null
                            )
                        )
                    }
                }
                is RateFetchResult.CachedOffline -> {
                    currentRates = res.data.rates
                    val outdated = res.data.isOutdated()
                    val bannerMsg = if (outdated) {
                        "${res.reason} Rates are over 24 hours old and may be outdated."
                    } else {
                        res.reason
                    }
                    _uiState.update { state ->
                        recalculate(
                            state.copy(
                                isLoading = false,
                                availableCodes = res.data.rates.keys,
                                lastUpdatedText = formatTimestamp(res.data.updatedAtMillis),
                                statusBanner = bannerMsg,
                                isOutdatedBanner = true,
                                errorMessage = null
                            )
                        )
                    }
                }
                is RateFetchResult.Failure -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            statusBanner = res.message,
                            isOutdatedBanner = true
                        )
                    }
                }
            }
        }
    }

    fun onAmountChange(newText: String) {
        // Allow digits and at most one decimal point
        val filtered = buildString {
            var dotSeen = false
            for (ch in newText) {
                if (ch.isDigit()) {
                    append(ch)
                } else if (ch == '.' && !dotSeen) {
                    dotSeen = true
                    append(ch)
                }
            }
        }
        if (filtered.length > 16) return
        _uiState.update { state ->
            recalculate(state.copy(amountText = filtered, errorMessage = null))
        }
    }

    fun onSwapCurrencies() {
        _uiState.update { state ->
            recalculate(
                state.copy(
                    fromCode = state.toCode,
                    toCode = state.fromCode,
                    errorMessage = null
                )
            )
        }
    }

    fun onOpenPicker(forSource: Boolean) {
        _uiState.update { it.copy(pickingForSource = forSource, searchQuery = "") }
    }

    fun onDismissPicker() {
        _uiState.update { it.copy(pickingForSource = null, searchQuery = "") }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun onSelectCurrency(code: String) {
        _uiState.update { state ->
            val updated = when (state.pickingForSource) {
                true -> state.copy(fromCode = code, pickingForSource = null, searchQuery = "")
                false -> state.copy(toCode = code, pickingForSource = null, searchQuery = "")
                null -> state
            }
            recalculate(updated)
        }
    }

    fun onSaveToHistory() {
        _uiState.update { state ->
            if (state.convertedResult.isEmpty() || state.amountText.isEmpty()) return@update state
            val entry = ConversionHistoryItem(
                amount = state.amountText,
                fromCode = state.fromCode,
                result = state.convertedResult,
                toCode = state.toCode,
                unitRateText = state.unitRateText
            )
            val deduped = listOf(entry) + state.history.filterNot {
                it.amount == entry.amount && it.fromCode == entry.fromCode && it.toCode == entry.toCode
            }.take(19)
            state.copy(history = deduped)
        }
    }

    fun onSelectHistoryItem(item: ConversionHistoryItem) {
        _uiState.update { state ->
            recalculate(
                state.copy(
                    amountText = item.amount,
                    fromCode = item.fromCode,
                    toCode = item.toCode
                )
            )
        }
    }

    fun onClearHistory() {
        _uiState.update { it.copy(history = emptyList()) }
    }

    private fun recalculate(state: CurrencyUiState): CurrencyUiState {
        if (currentRates.isEmpty()) {
            return state.copy(convertedResult = "", unitRateText = "")
        }
        return when (
            val outcome = CurrencyConverterEngine.convert(
                amountText = state.amountText,
                fromCode = state.fromCode,
                toCode = state.toCode,
                ratesRelativeToBase = currentRates
            )
        ) {
            is ConversionOutcome.Success -> {
                state.copy(
                    convertedResult = outcome.formattedResult,
                    unitRateText = "1 ${state.fromCode} = ${outcome.formattedUnitRate} ${state.toCode}",
                    errorMessage = null
                )
            }
            is ConversionOutcome.Error -> {
                state.copy(
                    convertedResult = "",
                    unitRateText = "",
                    errorMessage = if (state.amountText.isEmpty()) null else outcome.message
                )
            }
        }
    }

    private fun formatTimestamp(millis: Long): String {
        val fmt = SimpleDateFormat("MMM d, HH:mm", Locale.getDefault())
        return fmt.format(Date(millis))
    }
}
