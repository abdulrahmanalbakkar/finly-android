package com.finly.app.presentation.settings

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finly.app.common.CurrencyConstants
import com.finly.app.data.local.entity.CategoryEntity
import com.finly.app.data.local.entity.TransactionEntity
import com.finly.app.domain.model.BackupData
import com.finly.app.domain.model.Currency
import com.finly.app.domain.model.TransactionType
import com.finly.app.domain.repository.CategoryRepository
import com.finly.app.domain.repository.TransactionRepository
import com.finly.app.domain.repository.UserPreferencesRepository
import com.finly.app.domain.usecase.GetDeletedTransactionsUseCase
import com.finly.app.worker.ReminderScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.InputStream
import java.io.OutputStream
import javax.inject.Inject

/**
 * ViewModel for the Settings screen.
 *
 * Manages app-wide settings including language, theme, currency preferences,
 * and data backup/restore operations.
 *
 * Key responsibilities:
 * - Load and display current user preferences
 * - Update language and theme settings
 * - Manage favorite currencies
 * - Export all user data to JSON backup file
 * - Import data from JSON backup file
 *
 * @property userPreferencesRepository Handles reading/writing user settings.
 * @property transactionRepository Provides transaction data for backup.
 * @property categoryRepository Provides category data for backup.
 */
@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
    private val transactionRepository: TransactionRepository,
    private val categoryRepository: CategoryRepository,
    getDeletedTransactionsUseCase: GetDeletedTransactionsUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsState())
    val state: StateFlow<SettingsState> = _state.asStateFlow()

    /** Count of deleted items for badge display. */
    val deletedItemsCount: StateFlow<Int> = getDeletedTransactionsUseCase()
        .map { it.size }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    /** JSON serializer configured for human-readable backup files. */
    private val json = Json { prettyPrint = true }

    init {
        loadSettings()
    }

    /** Loads user preferences and populates the UI state. */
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

    /** Updates the user's default currency for new transactions. */
    fun setDefaultCurrency(currencyCode: String) {
        viewModelScope.launch {
            userPreferencesRepository.setDefaultCurrency(currencyCode)
        }
    }

    /** Toggles a currency's favorite status for quick selection. */
    fun toggleFavoriteCurrency(currencyCode: String) {
        viewModelScope.launch {
            userPreferencesRepository.toggleFavoriteCurrency(currencyCode)
        }
    }

    /**
     * Changes the app's display language.
     *
     * Updates both the stored preference and applies the change
     * immediately via AppCompat's locale configuration.
     *
     * For Arabic, automatically detects the regional variant from the
     * device's system locale to ensure correct month names are displayed.
     *
     * @param language Language code (e.g., "en", "tr", "ar") or "system" for device default.
     */
    fun setLanguage(language: String) {
        viewModelScope.launch {
            userPreferencesRepository.setLanguage(language)
            
            if (language == "system") {
                AppCompatDelegate.setApplicationLocales(LocaleListCompat.getEmptyLocaleList())
            } else {
                // For Arabic, auto-detect regional variant from system locale
                val localeTag = if (language == "ar") {
                    val systemLocale = java.util.Locale.getDefault()
                    val systemCountry = systemLocale.country
                    
                    // Map system country to appropriate Arabic regional variant
                    when (systemCountry) {
                        "SY", "LB", "JO", "PS" -> "ar-SY"  // Levant → Syrian Arabic (Levantine calendar)
                        "IQ" -> "ar-IQ"                      // Iraq → Iraqi Arabic (Levantine calendar)
                        "SA", "AE", "KW", "BH", "QA", "OM", "YE" -> "ar-SA"  // Gulf → Saudi Arabic (Gregorian)
                        "EG", "SD", "LY", "TN", "DZ", "MA", "MR" -> "ar-EG"  // North Africa → Egyptian Arabic (Gregorian)
                        else -> "ar-EG"  // Default to Egyptian Arabic (most common)
                    }
                } else {
                    language
                }
                
                AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(localeTag))
            }
        }
    }

    /**
     * Changes the app's color theme.
     *
     * Updates both the stored preference and applies the change
     * immediately via AppCompat's night mode configuration.
     *
     * @param theme Theme mode: "system", "light", or "dark".
     */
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

    /**
     * Changes the app's color scheme.
     *
     * Updates the stored color scheme preference. The app will need to
     * recreate the activity to apply the new color scheme.
     *
     * @param colorScheme Color scheme name: "green", "blue", "purple", "orange", or "red".
     */
    fun setColorScheme(colorScheme: String, onComplete: () -> Unit) {
        viewModelScope.launch {
            userPreferencesRepository.setColorScheme(colorScheme)
            // Note: Activity recreation is needed to apply the new color scheme
            // This is handled in the UI layer callback
            onComplete()
        }
    }

    /**
     * Exports all user data to a JSON file.
     *
     * Creates a [BackupData] object containing all transactions and
     * categories, then writes it to the provided output stream.
     *
     * @param outputStream File stream to write the backup JSON.
     */
    fun backupData(outputStream: OutputStream) {
        viewModelScope.launch {
            try {
                val transactions = transactionRepository.getAllTransactionsOneShot()
                val categories = categoryRepository.getAllCategoriesOneShot()
                
                val backupData = BackupData(
                    transactions = transactions,
                    categories = categories
                )
                
                val jsonString = json.encodeToString(backupData)
                
                withContext(Dispatchers.IO) {
                    outputStream.bufferedWriter().use { writer ->
                        writer.write(jsonString)
                    }
                }
                
                _state.update { it.copy(backupRestoreMessage = "backup_success") }
            } catch (e: Exception) {
                e.printStackTrace()
                _state.update { it.copy(backupRestoreMessage = "backup_error") }
            }
        }
    }

    /**
     * Imports user data from a JSON backup file.
     *
     * Reads and parses [BackupData] from the input stream, then
     * inserts all transactions and categories into the database.
     * Uses REPLACE conflict strategy (updates existing, inserts new).
     *
     * @param inputStream File stream to read the backup JSON from.
     */
    fun restoreData(inputStream: InputStream) {
        viewModelScope.launch {
            try {
                val jsonString = withContext(Dispatchers.IO) {
                    inputStream.bufferedReader().use { reader ->
                        reader.readText()
                    }
                }
                
                val backupData = json.decodeFromString<BackupData>(jsonString)
                
                transactionRepository.insertAll(backupData.transactions)
                categoryRepository.insertAll(backupData.categories)
                
                _state.update { it.copy(backupRestoreMessage = "restore_success") }
            } catch (e: Exception) {
                e.printStackTrace()
                _state.update { it.copy(backupRestoreMessage = "restore_error") }
            }
        }
    }

    /** Clears the backup/restore status message after it's been shown. */
    fun clearBackupRestoreMessage() {
        _state.update { it.copy(backupRestoreMessage = null) }
    }

    /** Loads the total number of records that Delete Data will remove. */
    fun loadDeleteDataRecordCount() {
        viewModelScope.launch {
            val transactionsCount = transactionRepository.getTotalTransactionCount()
            val customCategoriesCount = categoryRepository.getCustomCategoryCount()
            _state.update {
                it.copy(
                    deleteDataRecordCount = transactionsCount + customCategoriesCount,
                    deleteDataTransactionCount = transactionsCount,
                    deleteDataCustomCategoryCount = customCategoriesCount
                )
            }
        }
    }

    /** Deletes all transactions and custom categories after user confirmation. */
    fun deleteAllData() {
        viewModelScope.launch {
            try {
                transactionRepository.deleteAllTransactions()
                categoryRepository.deleteAllCustomCategories()
                _state.update {
                    it.copy(
                        backupRestoreMessage = "delete_data_success",
                        deleteDataRecordCount = 0,
                        deleteDataTransactionCount = 0,
                        deleteDataCustomCategoryCount = 0
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
                _state.update { it.copy(backupRestoreMessage = "delete_data_error") }
            }
        }
    }

    /**
     * Enables or disables daily reminder notifications.
     *
     * @param enabled True to enable reminders, false to disable.
     * @param context Application context for scheduling/canceling work.
     */
    fun setReminderEnabled(enabled: Boolean, context: android.content.Context) {
        viewModelScope.launch {
            userPreferencesRepository.setReminderEnabled(enabled)
            if (enabled) {
                val prefs = userPreferencesRepository.getUserPreferences().first()
                ReminderScheduler.scheduleReminder(
                    context,
                    prefs.reminderTime,
                    prefs.reminderDays
                )
            } else {
                ReminderScheduler.cancelReminder(context)
            }
        }
    }

    /**
     * Sets the time for daily reminder notifications.
     *
     * @param time Time in 24-hour format (HH:mm).
     * @param context Application context for rescheduling work.
     */
    fun setReminderTime(time: String, context: android.content.Context) {
        viewModelScope.launch {
            userPreferencesRepository.setReminderTime(time)
            val prefs = userPreferencesRepository.getUserPreferences().first()
            if (prefs.reminderEnabled) {
                ReminderScheduler.scheduleReminder(
                    context,
                    time,
                    prefs.reminderDays
                )
            }
        }
    }

    /**
     * Sets which days of the week to show reminders.
     *
     * @param days Set of day numbers where 1=Monday, 7=Sunday.
     * @param context Application context for rescheduling work.
     */
    fun setReminderDays(days: Set<Int>, context: android.content.Context) {
        viewModelScope.launch {
            userPreferencesRepository.setReminderDays(days)
            val prefs = userPreferencesRepository.getUserPreferences().first()
            if (prefs.reminderEnabled) {
                ReminderScheduler.scheduleReminder(
                    context,
                    prefs.reminderTime,
                    days
                )
            }
        }
    }

    /**
     * Sets the pay period type.
     *
     * @param type Period type: "weekly", "biweekly", or "monthly".
     */
    fun setPeriodType(type: String) {
        viewModelScope.launch {
            userPreferencesRepository.setPeriodType(type)
        }
    }

    /**
     * Sets the start day for monthly periods.
     *
     * @param day Day of month (1-28).
     */
    fun setPeriodStartDayOfMonth(day: Int) {
        viewModelScope.launch {
            userPreferencesRepository.setPeriodStartDayOfMonth(day)
        }
    }

    /**
     * Sets the start day for weekly periods.
     *
     * @param day Day of week where 1=Monday, 7=Sunday.
     */
    fun setPeriodStartDayOfWeek(day: Int) {
        viewModelScope.launch {
            userPreferencesRepository.setPeriodStartDayOfWeek(day)
        }
    }

    /**
     * Sets the anchor date for bi-weekly/custom periods.
     *
     * @param date Unix timestamp of the anchor date.
     */
    fun setPeriodAnchorDate(date: Long) {
        viewModelScope.launch {
            userPreferencesRepository.setPeriodAnchorDate(date)
        }
    }

    /**
     * Sets the custom period length in days.
     *
     * @param length Number of days.
     */
    fun setPeriodLength(length: Int) {
        viewModelScope.launch {
            userPreferencesRepository.setPeriodLength(length)
        }
    }
}
