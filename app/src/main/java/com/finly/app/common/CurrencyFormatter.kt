package com.finly.app.common

import com.finly.app.domain.model.Currency
import java.text.NumberFormat
import java.util.Locale

/**
 * Utility for formatting monetary amounts with currency symbols.
 *
 * Handles proper number formatting with appropriate decimal places
 * and currency symbol placement (before or after the amount).
 */
object CurrencyFormatter {

    /**
     * Formats a monetary amount with currency symbol and optional sign.
     *
     * Handles both LTR and RTL currency symbols:
     * - LTR (e.g., USD): "$100.00"
     * - RTL (e.g., SAR): "100.00 ر.س"
     *
     * @param amount The numeric amount to format.
     * @param currency The currency containing symbol information.
     * @param showSign Whether to prepend +/- based on income/expense.
     * @param isIncome True for income (+), false for expense (-).
     * @return Formatted string like "+$100.00" or "-₺50.00".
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

        // RTL currencies: symbol comes after the amount
        return when (currency.code) {
            "SAR", "AED", "SYP" -> "$signPrefix$formattedAmount ${currency.symbol}"
            else -> "$signPrefix${currency.symbol}$formattedAmount"
        }
    }

    /**
     * Formats a number amount without any currency symbol.
     *
     * Useful for input fields or comparisons where only
     * the numeric value is needed.
     *
     * @param amount The numeric amount to format.
     * @return Formatted number string (e.g., "1,234.56").
     */
    fun formatAmount(amount: Double): String {
        return NumberFormat.getNumberInstance(Locale.US).apply {
            minimumFractionDigits = 0
            maximumFractionDigits = 2
        }.format(amount)
    }

    /**
     * Formats a monetary amount with currency code and optional sign.
     *
     * Simpler version that uses just the currency code when the full
     * Currency object is not available.
     *
     * @param amount The numeric amount to format.
     * @param currencyCode The ISO 4217 currency code (e.g., "USD").
     * @param showSign Whether to prepend +/- based on income/expense.
     * @param isIncome True for income (+), false for expense (-).
     * @return Formatted string like "+100.00 USD" or "-50.00 TRY".
     */
    fun formatSimple(
        amount: Double,
        currencyCode: String,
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

        return "$signPrefix$formattedAmount $currencyCode"
    }
}

