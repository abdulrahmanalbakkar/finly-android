package com.finly.app.common

import com.finly.app.domain.model.Currency
import java.text.NumberFormat
import java.util.Locale

/**
 * Utility object for formatting currency amounts.
 */
object CurrencyFormatter {

    /**
     * Formats an amount with the appropriate currency symbol.
     * @param amount The numeric amount to format
     * @param currency The Currency object containing symbol info
     * @param showSign Whether to show +/- sign for income/expense
     * @param isIncome True for income (positive), false for expense (negative)
     * @return Formatted string like "+$100.00" or "-₺50.00"
     */
    fun format(
        amount: Double,
        currency: Currency,
        showSign: Boolean = false,
        isIncome: Boolean = true
    ): String {
        val formattedAmount = NumberFormat.getNumberInstance(Locale.US).apply {
            minimumFractionDigits = 0
            maximumFractionDigits = 2
        }.format(amount)

        val signPrefix = when {
            !showSign -> ""
            isIncome -> "+"
            else -> "-"
        }

        // For RTL currencies (Arabic), symbol typically comes after
        return when (currency.code) {
            "SAR", "AED", "SYP" -> "$signPrefix$formattedAmount ${currency.symbol}"
            else -> "$signPrefix${currency.symbol}$formattedAmount"
        }
    }

    /**
     * Simple format without sign, just symbol and amount.
     */
    fun formatSimple(amount: Double, currency: Currency): String {
        val formattedAmount = NumberFormat.getNumberInstance(Locale.US).apply {
            minimumFractionDigits = 0
            maximumFractionDigits = 2
        }.format(amount)

        return when (currency.code) {
            "SAR", "AED", "SYP" -> "$formattedAmount ${currency.symbol}"
            else -> "${currency.symbol}$formattedAmount"
        }
    }

    /**
     * Formats just the amount number without currency symbol.
     */
    fun formatAmount(amount: Double): String {
        return NumberFormat.getNumberInstance(Locale.US).apply {
            minimumFractionDigits = 0
            maximumFractionDigits = 2
        }.format(amount)
    }
}
