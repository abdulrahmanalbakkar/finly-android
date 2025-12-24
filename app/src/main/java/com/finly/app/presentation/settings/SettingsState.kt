package com.finly.app.presentation.settings

import com.finly.app.domain.model.Currency
import com.finly.app.domain.model.UserPreferences

/**
 * State for the Settings screen.
 */
data class SettingsState(
    val userPreferences: UserPreferences = UserPreferences(),
    val allCurrencies: List<Currency> = emptyList(),
    val selectedCurrency: Currency? = null,
    val isLoading: Boolean = true
)
