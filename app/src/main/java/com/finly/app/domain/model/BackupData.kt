package com.finly.app.domain.model

import kotlinx.serialization.Serializable

/**
 * Container for all user data that can be exported and imported.
 *
 * Used by the backup/restore feature to serialize the entire user's
 * financial data to a JSON file, which can be saved externally and
 * restored later (e.g., after reinstalling the app).
 *
 * @property transactions Complete list of all user transactions.
 * @property categories Complete list of all user categories (including custom ones).
 *
 * @see com.finly.app.presentation.settings.SettingsViewModel.backupData
 * @see com.finly.app.presentation.settings.SettingsViewModel.restoreData
 */
@Serializable
data class BackupData(
    val transactions: List<Transaction>,
    val categories: List<Category>
)
