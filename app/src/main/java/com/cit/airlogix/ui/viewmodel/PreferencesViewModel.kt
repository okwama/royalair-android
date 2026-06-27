package com.cit.airlogix.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cit.airlogix.data.model.CurrencyRates
import com.cit.airlogix.data.repository.AirlogixRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class CurrencyOption(
        val code: String,
        val name: String,
        val rate: Double? = null // relative to USD base
)

class PreferencesViewModel(private val repository: AirlogixRepository) : ViewModel() {

    // ── Language ─────────────────────────────────────────────────────────

    val selectedLanguageCode: StateFlow<String> =
            repository.sessionManager.language.stateIn(viewModelScope, SharingStarted.Eagerly, "en")

    fun setLanguage(code: String) {
        viewModelScope.launch { repository.sessionManager.setLanguage(code) }
    }

    // ── Currency ──────────────────────────────────────────────────────────

    val selectedCurrencyCode: StateFlow<String> =
            repository.sessionManager.currency.stateIn(
                    viewModelScope,
                    SharingStarted.Eagerly,
                    "USD"
            )

    private val _currencyRates = MutableStateFlow<CurrencyRates?>(null)
    val currencyRates: StateFlow<CurrencyRates?> = _currencyRates.asStateFlow()

    private val _ratesLoading = MutableStateFlow(false)
    val ratesLoading: StateFlow<Boolean> = _ratesLoading.asStateFlow()

    init {
        loadRates()
    }

    fun loadRates() {
        viewModelScope.launch {
            _ratesLoading.value = true
            repository.getCurrencyRates().onSuccess { resp ->
                if (resp.status && resp.rates != null) {
                    val apiBase = resp.base ?: "EUR"
                    val rawRates = resp.rates

                    val normalizedRates =
                            if (apiBase == "USD") {
                                rawRates
                            } else {
                                // If base is EUR, and we want USD base:
                                // rate_new(X) = rate_raw(X) / rate_raw(USD)
                                val usdRateInApiBase = rawRates["USD"] ?: 1.0
                                rawRates.mapValues { it.value / usdRateInApiBase }
                            }

                    _currencyRates.value = CurrencyRates(base = "USD", rates = normalizedRates)
                }
            }
            _ratesLoading.value = false
        }
    }

    fun setCurrency(code: String) {
        viewModelScope.launch { repository.sessionManager.setCurrency(code) }
    }

    // ── Supported options ─────────────────────────────────────────────────

    val LANGUAGES =
            listOf(
                    "en" to "English",
                    "fr" to "French",
                    "ar" to "Arabic",
                    "sw" to "Swahili",
                    "pt" to "Portuguese"
            )

    val CURRENCIES =
            listOf(
                    "USD" to "US Dollar",
                    "KES" to "Kenyan Shilling",
                    "EUR" to "Euro",
                    "GBP" to "British Pound",
                    "XAF" to "Central African Franc"
            )

    /** Build currency options enriched with live rates (relative to 1 USD base). */
    fun currencyOptions(): List<CurrencyOption> {
        val rates = _currencyRates.value?.rates
        return CURRENCIES.map { (code, name) -> CurrencyOption(code, name, rates?.get(code)) }
    }
}
