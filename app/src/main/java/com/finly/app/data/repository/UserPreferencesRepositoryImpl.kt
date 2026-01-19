package com.finly.app.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.finly.app.domain.model.UserPreferences
import com.finly.app.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * DataStore-backed implementation of UserPreferencesRepository.
 */
class UserPreferencesRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : UserPreferencesRepository {

    private companion object {
        val DEFAULT_CURRENCY_KEY = stringPreferencesKey("default_currency")
        val FAVORITE_CURRENCIES_KEY = stringSetPreferencesKey("favorite_currencies")
        val LANGUAGE_CODE_KEY = stringPreferencesKey("language_code")
        val THEME_KEY = stringPreferencesKey("theme")
        val COLOR_SCHEME_KEY = stringPreferencesKey("color_scheme")
        val IS_FIRST_LAUNCH_KEY = booleanPreferencesKey("is_first_launch")
        val HAS_COMPLETED_ONBOARDING_KEY = booleanPreferencesKey("has_completed_onboarding")
        val DEFAULT_INCOME_CATEGORY_ID_KEY = androidx.datastore.preferences.core.intPreferencesKey("default_income_category_id")
        val DEFAULT_EXPENSE_CATEGORY_ID_KEY = androidx.datastore.preferences.core.intPreferencesKey("default_expense_category_id")
        
        // Reminder settings
        val REMINDER_ENABLED_KEY = booleanPreferencesKey("reminder_enabled")
        val REMINDER_TIME_KEY = stringPreferencesKey("reminder_time")
        val REMINDER_DAYS_KEY = stringSetPreferencesKey("reminder_days")
        
        // Swipe hint flags
        val HAS_SHOWN_SWIPE_DELETE_HINT_KEY = booleanPreferencesKey("has_shown_swipe_delete_hint")
        val HAS_SHOWN_SWIPE_RESTORE_HINT_KEY = booleanPreferencesKey("has_shown_swipe_restore_hint")
        val HAS_SHOWN_FAB_SPOTLIGHT_KEY = booleanPreferencesKey("has_shown_fab_spotlight")
        
        // Pay period settings
        val PERIOD_TYPE_KEY = stringPreferencesKey("period_type")
        val PERIOD_START_DAY_OF_MONTH_KEY = androidx.datastore.preferences.core.intPreferencesKey("period_start_day_of_month")
        val PERIOD_START_DAY_OF_WEEK_KEY = androidx.datastore.preferences.core.intPreferencesKey("period_start_day_of_week")
        val PERIOD_ANCHOR_DATE_KEY = androidx.datastore.preferences.core.longPreferencesKey("period_anchor_date")
        val PERIOD_LENGTH_KEY = androidx.datastore.preferences.core.intPreferencesKey("period_length")
        val SELECTED_PERIOD_SELECTION_KEY = stringPreferencesKey("selected_period_selection")
    }

    override fun getUserPreferences(): Flow<UserPreferences> {
        return dataStore.data.map { preferences ->
            UserPreferences(
                defaultCurrencyCode = preferences[DEFAULT_CURRENCY_KEY] ?: "USD",
                favoriteCurrencyCodes = preferences[FAVORITE_CURRENCIES_KEY] ?: setOf("USD"),
                languageCode = preferences[LANGUAGE_CODE_KEY] ?: "system",
                theme = preferences[THEME_KEY] ?: "system",
                colorScheme = preferences[COLOR_SCHEME_KEY] ?: "green",
                isFirstLaunch = preferences[IS_FIRST_LAUNCH_KEY] ?: true,
                hasCompletedOnboarding = preferences[HAS_COMPLETED_ONBOARDING_KEY] ?: false,
                defaultIncomeCategoryId = preferences[DEFAULT_INCOME_CATEGORY_ID_KEY],
                defaultExpenseCategoryId = preferences[DEFAULT_EXPENSE_CATEGORY_ID_KEY],
                reminderEnabled = preferences[REMINDER_ENABLED_KEY] ?: true,
                reminderTime = preferences[REMINDER_TIME_KEY] ?: "20:00",
                reminderDays = preferences[REMINDER_DAYS_KEY]?.map { it.toInt() }?.toSet() ?: setOf(1, 2, 3, 4, 5, 6, 7),
                hasShownSwipeDeleteHint = preferences[HAS_SHOWN_SWIPE_DELETE_HINT_KEY] ?: false,
                hasShownSwipeRestoreHint = preferences[HAS_SHOWN_SWIPE_RESTORE_HINT_KEY] ?: false,
                hasShownFabSpotlight = preferences[HAS_SHOWN_FAB_SPOTLIGHT_KEY] ?: false,
                periodType = preferences[PERIOD_TYPE_KEY] ?: "monthly",
                periodStartDayOfMonth = preferences[PERIOD_START_DAY_OF_MONTH_KEY] ?: 1,
                periodStartDayOfWeek = preferences[PERIOD_START_DAY_OF_WEEK_KEY] ?: 1,
                periodLength = preferences[PERIOD_LENGTH_KEY] ?: 14,
                periodAnchorDate = preferences[PERIOD_ANCHOR_DATE_KEY],
                selectedPeriodSelection = preferences[SELECTED_PERIOD_SELECTION_KEY] ?: "current"
            )
        }
    }

    override suspend fun setDefaultCurrency(code: String) {
        dataStore.edit { preferences ->
            preferences[DEFAULT_CURRENCY_KEY] = code
            // Also add to favorites if not already there
            val favorites = preferences[FAVORITE_CURRENCIES_KEY]?.toMutableSet() ?: mutableSetOf()
            favorites.add(code)
            preferences[FAVORITE_CURRENCIES_KEY] = favorites
        }
    }

    override suspend fun addFavoriteCurrency(code: String) {
        dataStore.edit { preferences ->
            val favorites = preferences[FAVORITE_CURRENCIES_KEY]?.toMutableSet() ?: mutableSetOf()
            favorites.add(code)
            preferences[FAVORITE_CURRENCIES_KEY] = favorites
        }
    }

    override suspend fun removeFavoriteCurrency(code: String) {
        dataStore.edit { preferences ->
            val favorites = preferences[FAVORITE_CURRENCIES_KEY]?.toMutableSet() ?: mutableSetOf()
            // Ensure at least one currency exists
            if (favorites.size <= 1) return@edit
            
            favorites.remove(code)
            preferences[FAVORITE_CURRENCIES_KEY] = favorites
            
            // If we removed the default currency, set the last remaining one as default
            val defaultCurrency = preferences[DEFAULT_CURRENCY_KEY] ?: "USD"
            if (code == defaultCurrency && favorites.isNotEmpty()) {
                preferences[DEFAULT_CURRENCY_KEY] = favorites.last()
            }
        }
    }

    override suspend fun toggleFavoriteCurrency(code: String) {
        dataStore.edit { preferences ->
            val favorites = preferences[FAVORITE_CURRENCIES_KEY]?.toMutableSet() ?: mutableSetOf()
            
            if (favorites.contains(code)) {
                // Ensure at least one currency exists
                if (favorites.size <= 1) return@edit
                
                favorites.remove(code)
                preferences[FAVORITE_CURRENCIES_KEY] = favorites
                
                // If we removed the default currency, set the last remaining one as default
                val defaultCurrency = preferences[DEFAULT_CURRENCY_KEY] ?: "USD"
                if (code == defaultCurrency && favorites.isNotEmpty()) {
                    preferences[DEFAULT_CURRENCY_KEY] = favorites.last()
                }
            } else {
                favorites.add(code)
            }
            preferences[FAVORITE_CURRENCIES_KEY] = favorites
        }
    }

    override suspend fun setFirstLaunchComplete() {
        dataStore.edit { preferences ->
            preferences[IS_FIRST_LAUNCH_KEY] = false
        }
    }

    override suspend fun setOnboardingComplete() {
        dataStore.edit { preferences ->
            preferences[HAS_COMPLETED_ONBOARDING_KEY] = true
        }
    }

    override suspend fun setLanguage(code: String) {
        dataStore.edit { preferences ->
            preferences[LANGUAGE_CODE_KEY] = code
        }
    }

    override suspend fun setTheme(theme: String) {
        dataStore.edit { preferences ->
            preferences[THEME_KEY] = theme
        }
    }

    override suspend fun setColorScheme(colorScheme: String) {
        dataStore.edit { preferences ->
            preferences[COLOR_SCHEME_KEY] = colorScheme
        }
    }

    override suspend fun setDefaultCategory(type: com.finly.app.domain.model.TransactionType, categoryId: Int) {
        dataStore.edit { preferences ->
            when (type) {
                com.finly.app.domain.model.TransactionType.INCOME -> preferences[DEFAULT_INCOME_CATEGORY_ID_KEY] = categoryId
                com.finly.app.domain.model.TransactionType.EXPENSE -> preferences[DEFAULT_EXPENSE_CATEGORY_ID_KEY] = categoryId
            }
        }
    }

    override suspend fun setReminderEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[REMINDER_ENABLED_KEY] = enabled
        }
    }

    override suspend fun setReminderTime(time: String) {
        dataStore.edit { preferences ->
            preferences[REMINDER_TIME_KEY] = time
        }
    }

    override suspend fun setReminderDays(days: Set<Int>) {
        dataStore.edit { preferences ->
            preferences[REMINDER_DAYS_KEY] = days.map { it.toString() }.toSet()
        }
    }

    override suspend fun setSwipeDeleteHintShown() {
        dataStore.edit { preferences ->
            preferences[HAS_SHOWN_SWIPE_DELETE_HINT_KEY] = true
        }
    }

    override suspend fun setSwipeRestoreHintShown() {
        dataStore.edit { preferences ->
            preferences[HAS_SHOWN_SWIPE_RESTORE_HINT_KEY] = true
        }
    }

    override suspend fun setFabSpotlightShown() {
        dataStore.edit { preferences ->
            preferences[HAS_SHOWN_FAB_SPOTLIGHT_KEY] = true
        }
    }

    override suspend fun setPeriodType(type: String) {
        dataStore.edit { preferences ->
            preferences[PERIOD_TYPE_KEY] = type
        }
    }

    override suspend fun setPeriodStartDayOfMonth(day: Int) {
        dataStore.edit { preferences ->
            preferences[PERIOD_START_DAY_OF_MONTH_KEY] = day.coerceIn(1, 28)
        }
    }

    override suspend fun setPeriodStartDayOfWeek(day: Int) {
        dataStore.edit { preferences ->
            preferences[PERIOD_START_DAY_OF_WEEK_KEY] = day.coerceIn(1, 7)
        }
    }

    override suspend fun setPeriodAnchorDate(date: Long) {
        dataStore.edit { preferences ->
            preferences[PERIOD_ANCHOR_DATE_KEY] = date
        }
    }

    override suspend fun setPeriodLength(length: Int) {
        dataStore.edit { preferences ->
            preferences[PERIOD_LENGTH_KEY] = length
        }
    }

    override suspend fun setSelectedPeriodSelection(selection: String) {
        dataStore.edit { preferences ->
            preferences[SELECTED_PERIOD_SELECTION_KEY] = selection
        }
    }
}
