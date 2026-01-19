package com.finly.app.domain.repository

import com.finly.app.domain.model.TransactionType
import com.finly.app.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for user preferences and settings.
 *
 * Manages app-wide settings stored in DataStore including
 * currency preferences, theme, language, and default categories.
 * All preferences persist across app restarts.
 *
 * @see com.finly.app.data.repository.UserPreferencesRepositoryImpl
 */
interface UserPreferencesRepository {
    
    /**
     * Observes user preferences as a reactive stream.
     *
     * Emits a new [UserPreferences] object whenever any
     * preference value changes. Use this for reactive UI updates.
     *
     * @return Flow emitting current preferences.
     */
    fun getUserPreferences(): Flow<UserPreferences>

    /**
     * Sets the default currency for new transactions.
     *
     * This currency is automatically selected when adding
     * a new transaction.
     *
     * @param code ISO 4217 currency code (e.g., "USD", "EUR").
     */
    suspend fun setDefaultCurrency(code: String)

    /**
     * Adds a currency to the user's favorites list.
     *
     * Favorite currencies appear in the quick-select dropdown
     * when adding transactions.
     *
     * @param code ISO 4217 currency code to add.
     */
    suspend fun addFavoriteCurrency(code: String)

    /**
     * Removes a currency from the user's favorites list.
     *
     * @param code ISO 4217 currency code to remove.
     */
    suspend fun removeFavoriteCurrency(code: String)

    /**
     * Toggles a currency's favorite status.
     *
     * If the currency is a favorite, it's removed.
     * If it's not a favorite, it's added.
     *
     * @param code ISO 4217 currency code to toggle.
     */
    suspend fun toggleFavoriteCurrency(code: String)

    /**
     * Marks the initial app setup as complete.
     *
     * After calling this, [UserPreferences.isFirstLaunch] returns false.
     * Used to prevent re-running first-launch logic.
     */
    suspend fun setFirstLaunchComplete()

    /**
     * Marks the onboarding flow as complete.
     *
     * After calling this, [UserPreferences.hasCompletedOnboarding] returns true.
     * Used to prevent showing onboarding on subsequent app launches.
     */
    suspend fun setOnboardingComplete()

    /**
     * Sets the app's display language.
     *
     * @param code Language code (e.g., "en", "tr", "ar") or "system" for device default.
     */
    suspend fun setLanguage(code: String)

    /**
     * Sets the app's color theme.
     *
     * @param theme Theme mode: "system" (follow device), "light", or "dark".
     */
    suspend fun setTheme(theme: String)

    /**
     * Sets the app's color scheme.
     *
     * @param colorScheme Color scheme name: "green", "blue", "purple", "orange", or "red".
     */
    suspend fun setColorScheme(colorScheme: String)

    /**
     * Sets the default category for a transaction type.
     *
     * When creating a new transaction, this category is
     * automatically selected based on the transaction type.
     *
     * @param type The transaction type (INCOME or EXPENSE).
     * @param categoryId The category ID to set as default.
     */
    suspend fun setDefaultCategory(type: TransactionType, categoryId: Int)

    /**
     * Enables or disables daily reminder notifications.
     *
     * @param enabled True to enable reminders, false to disable.
     */
    suspend fun setReminderEnabled(enabled: Boolean)

    /**
     * Sets the time for daily reminder notifications.
     *
     * @param time Time in 24-hour format (HH:mm), e.g., "20:00" for 8 PM.
     */
    suspend fun setReminderTime(time: String)

    /**
     * Sets which days of the week to show reminders.
     *
     * @param days Set of day numbers where 1=Monday, 7=Sunday.
     */
    suspend fun setReminderDays(days: Set<Int>)

    /**
     * Marks the swipe-to-delete hint as shown.
     * After calling this, the hint animation won't show again on HomeScreen.
     */
    suspend fun setSwipeDeleteHintShown()

    /**
     * Marks the swipe-to-restore hint as shown.
     * After calling this, the hint animation won't show again on DeletedItemsScreen.
     */
    suspend fun setSwipeRestoreHintShown()

    /**
     * Marks the FAB spotlight as shown.
     * After calling this, the spotlight overlay won't show again on HomeScreen.
     */
    suspend fun setFabSpotlightShown()

    // ========== Pay Period Settings ==========

    /**
     * Sets the pay period type.
     *
     * @param type Period type: "weekly", "biweekly", or "monthly".
     */
    suspend fun setPeriodType(type: String)

    /**
     * Sets the start day for monthly periods.
     *
     * @param day Day of month (1-28). Dates 29-31 are avoided for consistency.
     */
    suspend fun setPeriodStartDayOfMonth(day: Int)

    /**
     * Sets the start day for weekly periods.
     *
     * @param day Day of week where 1=Monday, 7=Sunday.
     */
    suspend fun setPeriodStartDayOfWeek(day: Int)

    /**
     * Sets the anchor date for bi-weekly periods.
     *
     * The anchor date is used as a reference point to calculate
     * 14-day period boundaries.
     *
     * @param date Unix timestamp of the anchor date.
     */
    suspend fun setPeriodAnchorDate(date: Long)

    /**
     * Sets the custom period length in days.
     *
     * @param length Number of days for the custom period (e.g., 14, 30).
     */
    suspend fun setPeriodLength(length: Int)

    /**
     * Sets the selected period selection for the home screen.
     *
     * @param selection Period selection: "current", "previous", or "all_time".
     *                  CustomRange is not persisted - defaults to "current" on restart.
     */
    suspend fun setSelectedPeriodSelection(selection: String)
}
