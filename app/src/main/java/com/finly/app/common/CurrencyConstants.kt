package com.finly.app.common

import com.finly.app.R
import com.finly.app.domain.model.Currency

/**
 * Constants for supported currencies with locale-based detection.
 */
object CurrencyConstants {

    val supportedCurrencies = listOf(
        Currency(code = "USD", symbol = "$", nameResId = R.string.currency_usd),
        Currency(code = "EUR", symbol = "€", nameResId = R.string.currency_eur),
        Currency(code = "TRY", symbol = "₺", nameResId = R.string.currency_try),
        Currency(code = "SAR", symbol = "ر.س", nameResId = R.string.currency_sar),
        Currency(code = "AED", symbol = "د.إ", nameResId = R.string.currency_aed),
        Currency(code = "SYP", symbol = "ل.س", nameResId = R.string.currency_syp),
        Currency(code = "GBP", symbol = "£", nameResId = R.string.currency_gbp),
        Currency(code = "JPY", symbol = "¥", nameResId = R.string.currency_jpy)
    )

    // Map of country codes to currency codes
    private val countryToCurrency = mapOf(
        "US" to "USD",
        "TR" to "TRY",
        "SA" to "SAR",
        "AE" to "AED",
        "SY" to "SYP",
        "GB" to "GBP",
        "JP" to "JPY",
        // Eurozone countries
        "DE" to "EUR",
        "FR" to "EUR",
        "IT" to "EUR",
        "ES" to "EUR",
        "NL" to "EUR",
        "BE" to "EUR",
        "AT" to "EUR",
        "PT" to "EUR",
        "GR" to "EUR",
        "IE" to "EUR",
        "FI" to "EUR"
    )

    /**
     * Gets the default currency code based on the device's country code.
     * Falls back to USD if the country is not in the mapping.
     */
    fun getDefaultCurrencyForCountry(countryCode: String): String {
        return countryToCurrency[countryCode.uppercase()] ?: "USD"
    }

    /**
     * Gets a Currency object by its code.
     */
    fun getCurrencyByCode(code: String): Currency? {
        return supportedCurrencies.find { it.code == code }
    }
}
