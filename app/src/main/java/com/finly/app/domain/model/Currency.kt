package com.finly.app.domain.model

/**
 * Represents a currency with its code, symbol, and display name.
 */
data class Currency(
    val code: String,        // ISO 4217 code (e.g., "USD", "TRY")
    val symbol: String,      // Currency symbol (e.g., "$", "₺")
    val nameResId: Int       // String resource ID for localized name
)
