package com.finly.app.presentation.settings

import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finly.app.common.CurrencyConstants
import com.finly.app.domain.repository.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import androidx.core.os.LocaleListCompat

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsState())
    val state: StateFlow<SettingsState> = _state.asStateFlow()

    init {
        loadSettings()
    }

    private fun loadSettings() {
        viewModelScope.launch {
            userPreferencesRepository.getUserPreferences().collect { prefs ->
                val allCurrencies = CurrencyConstants.supportedCurrencies
                val selectedCurrency = CurrencyConstants.getCurrencyByCode(prefs.defaultCurrencyCode)
                
                _state.update { currentState ->
                    currentState.copy(
                        userPreferences = prefs,
                        allCurrencies = allCurrencies,
                        selectedCurrency = selectedCurrency,
                        isLoading = false
                    )
                }
            }
        }
    }

    fun setDefaultCurrency(currencyCode: String) {
        viewModelScope.launch {
            userPreferencesRepository.setDefaultCurrency(currencyCode)
        }
    }

    fun toggleFavoriteCurrency(currencyCode: String) {
        viewModelScope.launch {
            userPreferencesRepository.toggleFavoriteCurrency(currencyCode)
        }
    }

    fun setLanguage(language: String) {
        viewModelScope.launch {
            // 1. Save to preferences
            userPreferencesRepository.setLanguage(language)
            
            // 2. Apply to app
            if (language == "system") {
                AppCompatDelegate.setApplicationLocales(LocaleListCompat.getEmptyLocaleList())
            } else {
                AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(language))
            }
        }
    }

    fun setTheme(theme: String) {
        viewModelScope.launch {
            userPreferencesRepository.setTheme(theme)
            val mode = when (theme) {
                "light" -> AppCompatDelegate.MODE_NIGHT_NO
                "dark" -> AppCompatDelegate.MODE_NIGHT_YES
                else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            }
            AppCompatDelegate.setDefaultNightMode(mode)
        }
    }
}
