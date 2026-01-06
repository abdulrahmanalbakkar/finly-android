package com.finly.app.presentation.deleted_items

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finly.app.domain.model.Transaction
import com.finly.app.domain.repository.UserPreferencesRepository
import com.finly.app.domain.usecase.GetDeletedTransactionsUseCase
import com.finly.app.domain.usecase.PermanentlyDeleteAllTransactionsUseCase
import com.finly.app.domain.usecase.PermanentlyDeleteTransactionUseCase
import com.finly.app.domain.usecase.RestoreAllTransactionsUseCase
import com.finly.app.domain.usecase.RestoreTransactionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for the Deleted Items screen.
 *
 * Manages the list of soft-deleted transactions and provides
 * actions for restoring or permanently deleting them.
 */
@HiltViewModel
class DeletedItemsViewModel @Inject constructor(
    getDeletedTransactionsUseCase: GetDeletedTransactionsUseCase,
    private val restoreTransactionUseCase: RestoreTransactionUseCase,
    private val permanentlyDeleteTransactionUseCase: PermanentlyDeleteTransactionUseCase,
    private val permanentlyDeleteAllTransactionsUseCase: PermanentlyDeleteAllTransactionsUseCase,
    private val restoreAllTransactionsUseCase: RestoreAllTransactionsUseCase,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    /**
     * Flow of deleted transactions.
     */
    val deletedTransactions: StateFlow<List<Transaction>> = getDeletedTransactionsUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    /**
     * Whether to show the swipe hint animation.
     */
    val showSwipeRestoreHint: StateFlow<Boolean> = combine(
        userPreferencesRepository.getUserPreferences(),
        deletedTransactions
    ) { prefs, transactions ->
        !prefs.hasShownSwipeRestoreHint && transactions.isNotEmpty()
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage

    /**
     * Restores a single transaction to active state.
     */
    fun restoreTransaction(transaction: Transaction) {
        viewModelScope.launch {
            restoreTransactionUseCase(transaction)
            _actionMessage.value = "transaction_restored"
        }
    }

    /**
     * Permanently deletes a single transaction.
     */
    fun permanentlyDeleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            permanentlyDeleteTransactionUseCase(transaction)
            _actionMessage.value = "transaction_deleted_permanently"
        }
    }

    /**
     * Permanently deletes all soft-deleted transactions.
     */
    fun emptyTrash() {
        viewModelScope.launch {
            permanentlyDeleteAllTransactionsUseCase()
            _actionMessage.value = "all_items_deleted"
        }
    }

    /**
     * Restores all soft-deleted transactions.
     */
    fun restoreAll() {
        viewModelScope.launch {
            restoreAllTransactionsUseCase()
            _actionMessage.value = "all_items_restored"
        }
    }

    /**
     * Clears the action message after it's been shown.
     */
    fun clearActionMessage() {
        _actionMessage.value = null
    }

    /**
     * Marks the swipe-to-restore hint as shown.
     */
    fun onSwipeRestoreHintShown() {
        viewModelScope.launch {
            userPreferencesRepository.setSwipeRestoreHintShown()
        }
    }
}

