package com.silver.calculator.currency

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

sealed class ConversionOutcome {
    data class Success(
        val convertedAmount: BigDecimal,
        val formattedResult: String,
        val unitRate: BigDecimal,
        val formattedUnitRate: String
    ) : ConversionOutcome()

    data class Error(val message: String) : ConversionOutcome()
}

object CurrencyConverterEngine {
    private val MATH_CONTEXT = MathContext(16, RoundingMode.HALF_UP)

    fun convert(
        amountText: String,
        fromCode: String,
        toCode: String,
        ratesRelativeToBase: Map<String, Double>
    ): ConversionOutcome {
        val cleaned = amountText.trim().replace(",", "")
        if (cleaned.isEmpty() || cleaned == ".") {
            return ConversionOutcome.Error("Enter an amount to convert")
        }

        val amount = cleaned.toBigDecimalOrNull()
            ?: return ConversionOutcome.Error("Invalid amount")

        if (amount < BigDecimal.ZERO) {
            return ConversionOutcome.Error("Amount cannot be negative")
        }

        if (ratesRelativeToBase.isEmpty()) {
            return ConversionOutcome.Error("Exchange rates are not loaded yet")
        }

        val fromRateDouble = ratesRelativeToBase[fromCode.uppercase()]
            ?: return ConversionOutcome.Error("Unsupported currency: $fromCode")
        val toRateDouble = ratesRelativeToBase[toCode.uppercase()]
            ?: return ConversionOutcome.Error("Unsupported currency: $toCode")

        if (fromRateDouble <= 0.0 || toRateDouble <= 0.0) {
            return ConversionOutcome.Error("Invalid exchange rate for $fromCode/$toCode")
        }

        val fromRate = BigDecimal.valueOf(fromRateDouble)
        val toRate = BigDecimal.valueOf(toRateDouble)

        val unitRate = if (fromCode.equals(toCode, ignoreCase = true)) {
            BigDecimal.ONE
        } else {
            toRate.divide(fromRate, MATH_CONTEXT)
        }

        val converted = amount.multiply(unitRate, MATH_CONTEXT)
        return ConversionOutcome.Success(
            convertedAmount = converted,
            formattedResult = formatAmount(converted),
            unitRate = unitRate,
            formattedUnitRate = formatUnitRate(unitRate)
        )
    }

    fun formatAmount(value: BigDecimal): String {
        if (value.compareTo(BigDecimal.ZERO) == 0) return "0.00"
        val abs = value.abs()
        val scale = when {
            abs >= BigDecimal("1000") -> 2
            abs >= BigDecimal("1") -> 2
            abs >= BigDecimal("0.01") -> 4
            else -> 6
        }
        val rounded = value.setScale(scale, RoundingMode.HALF_UP)
        return if (scale <= 2) {
            rounded.toPlainString()
        } else {
            rounded.stripTrailingZeros().toPlainString()
        }
    }

    fun formatUnitRate(rate: BigDecimal): String {
        val abs = rate.abs()
        val scale = when {
            abs >= BigDecimal("100") -> 2
            abs >= BigDecimal("1") -> 4
            else -> 6
        }
        return rate.setScale(scale, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString()
    }
}
