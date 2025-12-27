package com.finly.app.common

import com.finly.app.R
import com.finly.app.domain.model.Currency

/**
 * Constants for supported currencies with locale-based detection.
 */
object CurrencyConstants {

    private val EXTENDED_CURRENCY_SYMBOLS = mapOf(
        "AUD" to "$",
        "CAD" to "$",
        "CHF" to "Fr.",
        "CNY" to "¥",
        "HKD" to "$",
        "NZD" to "$",
        "SEK" to "kr",
        "KRW" to "₩",
        "SGD" to "$",
        "NOK" to "kr",
        "MXN" to "$",
        "INR" to "₹",
        "RUB" to "₽",
        "ZAR" to "R",
        "BRL" to "R$",
        "TWD" to "NT$",
        "DKK" to "kr",
        "PLN" to "zł",
        "THB" to "฿",
        "IDR" to "Rp",
        "HUF" to "Ft",
        "CZK" to "Kč",
        "ILS" to "₪",
        "CLP" to "$",
        "PHP" to "₱",
        "ARS" to "$",
        "COP" to "$",
        "EGP" to "E£",
        "MYR" to "RM",
        "VND" to "₫",
        "IQD" to "ع.د",
        "JOD" to "د.ا",
        "KWD" to "د.ك",
        "LBP" to "ل.ل",
        "OMR" to "ر.ع",
        "QAR" to "ر.ق",
        "BHD" to "د.ب",
        "DZD" to "د.ج",
        "MAD" to "د.م.",
        "TND" to "د.ت",
        "LYD" to "ل.د",
        "YER" to "ر.ي"
    )

    val supportedCurrencies: List<Currency> by lazy {
        val priorityCurrencies = listOf(
            Currency(code = "USD", symbol = "$", nameResId = R.string.currency_usd),
            Currency(code = "EUR", symbol = "€", nameResId = R.string.currency_eur),
            Currency(code = "TRY", symbol = "₺", nameResId = R.string.currency_try),
            Currency(code = "SAR", symbol = "ر.س", nameResId = R.string.currency_sar),
            Currency(code = "AED", symbol = "د.إ", nameResId = R.string.currency_aed),
            Currency(code = "SYP", symbol = "ل.س", nameResId = R.string.currency_syp),
            Currency(code = "GBP", symbol = "£", nameResId = R.string.currency_gbp),
            Currency(code = "JPY", symbol = "¥", nameResId = R.string.currency_jpy)
        )

        val existingCodes = priorityCurrencies.map { it.code }.toSet()
        
        val otherCurrencies = java.util.Currency.getAvailableCurrencies()
            .filter { !existingCodes.contains(it.currencyCode) }
            .map { javaCurrency ->
                val symbol = EXTENDED_CURRENCY_SYMBOLS[javaCurrency.currencyCode] 
                    ?: javaCurrency.getSymbol(java.util.Locale.getDefault())
                    ?: javaCurrency.currencyCode
                
                Currency(
                    code = javaCurrency.currencyCode,
                    symbol = symbol
                )
            }
            .sortedBy { it.code }

        priorityCurrencies + otherCurrencies
    }

    // Map of country codes to currency codes
    // Dynamic map of country codes to currency codes
    private val countryToCurrency: Map<String, String> by lazy {
        val map = mutableMapOf<String, String>()
        
        // Add priority overrides first
        map["US"] = "USD"
        map["TR"] = "TRY"
        map["SA"] = "SAR"
        map["AE"] = "AED"
        map["SY"] = "SYP"
        map["GB"] = "GBP"
        map["JP"] = "JPY"
        
        // Populate from all available locales
        java.util.Locale.getAvailableLocales().forEach { locale ->
            try {
                if (locale.country.isNotEmpty()) {
                    val currency = java.util.Currency.getInstance(locale)
                    if (currency != null && !map.containsKey(locale.country)) {
                        map[locale.country] = currency.currencyCode
                    }
                }
            } catch (e: Exception) {
                // Ignore locales with no currency
            }
        }
        map
    }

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
