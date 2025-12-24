package com.finly.app.presentation.settings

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
}
