package com.finly.app.presentation.transaction_details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finly.app.domain.model.Transaction
import com.finly.app.domain.usecase.GetTransactionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * UI State for the Transaction Details screen.
 */
data class TransactionDetailsState(
    // The currently selected/displayed transaction (for backward compatibility / single view)
    val transaction: Transaction? = null,
    // Map of loaded transactions for the pager
    val loadedTransactions: Map<Int, Transaction> = emptyMap(),
    // List of all transaction IDs in the current context
    val transactionIds: List<Int> = emptyList(),
    // Current index in the list
    val currentIndex: Int = 0,
    val isLoading: Boolean = false
) {
    val totalCount: Int get() = transactionIds.size
}

/**
 * ViewModel for the Transaction Details screen.
 * Loads a transaction by ID for display.
 */
@HiltViewModel
class TransactionDetailsViewModel @Inject constructor(
    private val getTransactionUseCase: GetTransactionUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _state = MutableStateFlow(TransactionDetailsState())
    val state = _state.asStateFlow()
    
    private val initialTransactionId: Int = savedStateHandle.get<Int>("transactionId") ?: -1
    
    val transactionId: Int
        get() {
            val ids = state.value.transactionIds
            return if (ids.isNotEmpty()) {
                ids.getOrElse(state.value.currentIndex) { initialTransactionId }
            } else {
                initialTransactionId
            }
        }

    init {
        // Initial load for the specific ID passed in navigation
        if (transactionId != -1) {
            loadTransaction(transactionId)
        }
    }

    fun setTransactionIds(ids: IntArray) {
        val idList = ids.toList()
        if (idList.isNotEmpty()) {
            val initialIndex = idList.indexOf(transactionId).coerceAtLeast(0)
            _state.update { 
                it.copy(
                    transactionIds = idList,
                    currentIndex = initialIndex
                ) 
            }
        }
    }

    fun getTransactionIdForPage(page: Int): Int {
        val ids = _state.value.transactionIds
        return if (page in ids.indices) ids[page] else -1
    }

    fun loadTransactionForPage(page: Int) {
        val id = getTransactionIdForPage(page)
        if (id != -1) {
            loadTransaction(id)
        }
    }

    fun onPageChanged(page: Int) {
        _state.update { it.copy(currentIndex = page) }
        val id = getTransactionIdForPage(page)
        // Optionally update the 'current' transaction pointer if needed
        // but the UI seems to rely mainly on loadedTransactions for the pager content
    }

    private fun loadTransaction(id: Int) {
        // We don't want to set global isLoading = true every time we swipe,
        // so we might want to handle loading state per item or just be optimistic.
        // For now, let's keep it simple.
        viewModelScope.launch {
            val transaction = getTransactionUseCase(id)
            if (transaction != null) {
                _state.update { currentState ->
                    val newMap = currentState.loadedTransactions.toMutableMap()
                    newMap[id] = transaction
                    
                    // If this is the *initial* transaction or current one, update 'transaction' property too
                    val isCurrent = (id == transactionId) || 
                                    (currentState.transactionIds.getOrNull(currentState.currentIndex) == id)
                    
                    currentState.copy(
                        loadedTransactions = newMap,
                        transaction = if (isCurrent) transaction else currentState.transaction,
                        isLoading = false
                    )
                }
            }
        }
    }

    /**
     * Refresh transaction data silently. Called when returning from edit screen.
     */
    fun refreshTransaction() {
        if (transactionId != -1) {
            loadTransaction(transactionId)
        }
    }
}
