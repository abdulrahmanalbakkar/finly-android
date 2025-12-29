package com.finly.app.presentation.settings

import com.finly.app.domain.model.Currency
import com.finly.app.domain.model.UserPreferences

/**
 * UI state for the Settings screen.
 *
 * Contains all data needed to render settings options including
 * user preferences and available currencies.
 *
 * @property userPreferences Current user settings from DataStore.
 * @property allCurrencies Complete list of supported currencies.
 * @property selectedCurrency User's current default currency.
 * @property isLoading True while initial data is loading.
 * @property backupRestoreMessage Status message for backup/restore operations (null = no message).
 */
data class SettingsState(
    val userPreferences: UserPreferences = UserPreferences(),
    val allCurrencies: List<Currency> = emptyList(),
    val selectedCurrency: Currency? = null,
    val isLoading: Boolean = true,
    val backupRestoreMessage: String? = null
)
