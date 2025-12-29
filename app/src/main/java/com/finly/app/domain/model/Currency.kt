package com.finly.app.domain.model

/**
 * Represents a currency with its display properties.
 *
 * Used throughout the app for formatting monetary amounts and allowing
 * users to select their preferred currencies.
 *
 * @property code ISO 4217 currency code (e.g., "USD", "EUR", "TRY", "SAR").
 * @property symbol The currency symbol used for display (e.g., "$", "€", "₺", "﷼").
 * @property nameResId Optional string resource ID for localized currency name. If null, uses system locale.
 */
data class Currency(
    val code: String,
    val symbol: String,
    val nameResId: Int? = null
) {
    /**
     * Returns the localized display name of the currency.
     *
     * Uses the system's [java.util.Currency] to get the locale-appropriate
     * name (e.g., "US Dollar" in English, "Dólar estadounidense" in Spanish).
     *
     * @return The localized currency name, or the currency code as fallback.
     */
    fun getDisplayName(): String {
        return try {
            java.util.Currency.getInstance(code).displayName
        } catch (e: Exception) {
            code
        }
    }
}
