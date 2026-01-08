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
    val transaction: Transaction? = null,
    val isLoading: Boolean = true
)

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
    
    val transactionId: Int = savedStateHandle.get<Int>("transactionId") ?: -1

    init {
        if (transactionId != -1) {
            loadTransaction(transactionId, showLoading = true)
        } else {
            _state.update { it.copy(isLoading = false) }
        }
    }

    private fun loadTransaction(id: Int, showLoading: Boolean = false) {
        viewModelScope.launch {
            if (showLoading) {
                _state.update { it.copy(isLoading = true) }
            }
            val transaction = getTransactionUseCase(id)
            _state.update { 
                it.copy(
                    transaction = transaction,
                    isLoading = false
                )
            }
        }
    }

    /**
     * Refresh transaction data silently. Called when returning from edit screen.
     */
    fun refreshTransaction() {
        if (transactionId != -1) {
            loadTransaction(transactionId, showLoading = false)
        }
    }
}
