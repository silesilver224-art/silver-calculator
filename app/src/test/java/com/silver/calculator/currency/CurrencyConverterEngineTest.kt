package com.silver.calculator.currency

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CurrencyConverterEngineTest {

    private val sampleRates = mapOf(
        "USD" to 1.0,
        "EUR" to 0.92,
        "GBP" to 0.79,
        "NGN" to 1600.0,
        "JPY" to 150.0
    )

    @Test
    fun directAndCrossCurrencyConversion() {
        val usdToEur = CurrencyConverterEngine.convert("100", "USD", "EUR", sampleRates)
        assertTrue(usdToEur is ConversionOutcome.Success)
        assertEquals("92.00", (usdToEur as ConversionOutcome.Success).formattedResult)

        // Cross-rate: 100 EUR -> NGN = 100 * (1600 / 0.92) = 173913.04
        val eurToNgn = CurrencyConverterEngine.convert("100", "EUR", "NGN", sampleRates)
        assertTrue(eurToNgn is ConversionOutcome.Success)
        assertEquals("173913.04", (eurToNgn as ConversionOutcome.Success).formattedResult)
    }

    @Test
    fun sameCurrencyReturnsExactAmount() {
        val res = CurrencyConverterEngine.convert("250.50", "GBP", "GBP", sampleRates)
        assertTrue(res is ConversionOutcome.Success)
        val ok = res as ConversionOutcome.Success
        assertEquals("250.50", ok.formattedResult)
        assertEquals("1", ok.formattedUnitRate)
    }

    @Test
    fun handlesUnsupportedCurrencyAndInvalidInput() {
        val unsupported = CurrencyConverterEngine.convert("10", "USD", "XYZ", sampleRates)
        assertTrue(unsupported is ConversionOutcome.Error)

        val invalidAmount = CurrencyConverterEngine.convert("abc", "USD", "EUR", sampleRates)
        assertTrue(invalidAmount is ConversionOutcome.Error)

        val emptyRates = CurrencyConverterEngine.convert("10", "USD", "EUR", emptyMap())
        assertTrue(emptyRates is ConversionOutcome.Error)
    }

    @Test
    fun currencyCatalogSearchesByCodeNameAndCountry() {
        assertTrue(CurrencyCatalog.search("NGN").any { it.code == "NGN" })
        assertTrue(CurrencyCatalog.search("Naira").any { it.code == "NGN" })
        assertTrue(CurrencyCatalog.search("Nigeria").any { it.code == "NGN" })
        assertTrue(CurrencyCatalog.search("Switzerland").any { it.code == "CHF" })
    }
}
