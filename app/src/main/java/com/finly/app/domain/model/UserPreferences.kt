package com.finly.app.domain.model

/**
 * User preferences and settings persisted via DataStore.
 *
 * Contains all user-configurable options including currency preferences,
 * language settings, theme selection, and default category choices.
 * These preferences survive app restarts and are loaded at app launch.
 *
 * @property defaultCurrencyCode The user's primary currency for new transactions.
 * @property favoriteCurrencyCodes Set of currency codes shown in the quick-select dropdown.
 * @property languageCode App language override. "system" means follow device locale.
 * @property theme App theme setting: "system", "light", or "dark".
 * @property isFirstLaunch True on first app launch, used to trigger initial setup.
 * @property defaultIncomeCategoryId ID of the auto-selected category for new income transactions.
 * @property defaultExpenseCategoryId ID of the auto-selected category for new expense transactions.
 * @property hasCompletedOnboarding True after user completes the onboarding flow.
 */
data class UserPreferences(
    val defaultCurrencyCode: String = "USD",
    val favoriteCurrencyCodes: Set<String> = setOf("USD"),
    val languageCode: String = "system",
    val theme: String = "system",
    val colorScheme: String = "green",
    val isFirstLaunch: Boolean = true,
    val hasCompletedOnboarding: Boolean = false,
    val defaultIncomeCategoryId: Int? = null,
    val defaultExpenseCategoryId: Int? = null,
    
    // Reminder settings
    val reminderEnabled: Boolean = true,
    val reminderTime: String = "20:00", // 24-hour format HH:mm
    val reminderDays: Set<Int> = setOf(1, 2, 3, 4, 5, 6, 7), // 1=Mon, 7=Sun
    
    // Swipe hint flags
    val hasShownSwipeDeleteHint: Boolean = false,
    val hasShownSwipeRestoreHint: Boolean = false,
    val hasShownFabSpotlight: Boolean = false,
    
    // Pay period settings
    val periodType: String = "monthly",      // "weekly", "biweekly", "monthly"
    val periodStartDayOfMonth: Int = 1,      // For monthly: 1-28
    val periodStartDayOfWeek: Int = 1,       // For weekly: 1=Mon, 7=Sun
    val periodLength: Int = 14,              // For custom: number of days
    val periodAnchorDate: Long? = null,      // For biweekly/custom: reference start date
    val selectedPeriodSelection: String = "current" // "current", "previous", "all_time" (CustomRange not persisted)
)
