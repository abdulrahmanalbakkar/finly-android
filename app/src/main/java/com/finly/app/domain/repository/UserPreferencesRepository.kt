package com.finly.app.domain.repository

import com.finly.app.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for user preferences operations.
 */
interface UserPreferencesRepository {
    /**
     * Get the current user preferences as a Flow.
     */
    fun getUserPreferences(): Flow<UserPreferences>

    /**
     * Set the default currency code.
     */
    suspend fun setDefaultCurrency(code: String)

    /**
     * Add a currency to favorites.
     */
    suspend fun addFavoriteCurrency(code: String)

    /**
     * Remove a currency from favorites.
     */
    suspend fun removeFavoriteCurrency(code: String)

    /**
     * Toggle a currency in favorites (add if not present, remove if present).
     */
    suspend fun toggleFavoriteCurrency(code: String)

    /**
     * Mark first launch as complete.
     */
    suspend fun setFirstLaunchComplete()

    /**
     * Set the application language.
     * @param code Language code (e.g., "en", "tr", "ar") or "system" for system default.
     */
    suspend fun setLanguage(code: String)

    /**
     * Set the application theme.
     * @param theme Theme mode ("system", "light", "dark").
     */
    suspend fun setTheme(theme: String)

    /**
     * Set the default category ID for a specific transaction type.
     */
    suspend fun setDefaultCategory(type: com.finly.app.domain.model.TransactionType, categoryId: Int)
}
