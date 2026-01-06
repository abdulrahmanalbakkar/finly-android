package com.finly.app.presentation.add_transaction

import com.finly.app.domain.model.Category
import com.finly.app.domain.model.Currency
import com.finly.app.domain.model.TransactionType
import java.util.Calendar

/**
 * UI state for the Add/Edit Transaction screen.
 *
 * Contains form field values and available options for
 * category and currency selection.
 *
 * @property title Transaction description text.
 * @property amount Amount as a string (for text field binding).
 * @property type Current transaction type (INCOME or EXPENSE).
 * @property category Selected category name.
 * @property categories Available categories filtered by type.
 * @property selectedCurrencyCode ISO 4217 code of selected currency.
 * @property availableCurrencies User's favorite currencies for quick selection.
 * @property selectedDate Unix timestamp (milliseconds) for the transaction date.
 * @property selectedHour Hour of the transaction (0-23).
 * @property selectedMinute Minute of the transaction (0-59).
 * @property isLoading True while loading transaction data.
 * @property isEditing True when editing an existing transaction.
 * @property isSaving True while save operation is in progress (prevents duplicate saves).
 */
data class AddTransactionState(
    val title: String = "",
    val amount: String = "",
    val type: TransactionType = TransactionType.EXPENSE,
    val category: String = "",
    val categories: List<Category> = emptyList(),
    val selectedCurrencyCode: String = "",
    val availableCurrencies: List<Currency> = emptyList(),
    val selectedDate: Long = System.currentTimeMillis(),
    val selectedHour: Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY),
    val selectedMinute: Int = Calendar.getInstance().get(Calendar.MINUTE),
    val isLoading: Boolean = false,
    val isEditing: Boolean = false,
    val isSaving: Boolean = false
)