package com.finly.app.domain.model

/**
 * User preferences for app settings including currency configuration.
 */
data class UserPreferences(
    val defaultCurrencyCode: String = "USD",
    val favoriteCurrencyCodes: Set<String> = setOf("USD"),
    val languageCode: String = "system",
    val theme: String = "system",
    val isFirstLaunch: Boolean = true,
    val defaultIncomeCategoryId: Int? = null,
    val defaultExpenseCategoryId: Int? = null
)
