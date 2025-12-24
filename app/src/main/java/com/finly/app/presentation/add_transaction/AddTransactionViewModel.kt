package com.finly.app.presentation.add_transaction

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finly.app.domain.model.Transaction
import com.finly.app.domain.model.TransactionType
import com.finly.app.domain.usecase.AddTransactionUseCase
import com.finly.app.domain.usecase.InvalidTransactionException
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddTransactionViewModel @Inject constructor(
    private val addTransactionUseCase: AddTransactionUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(AddTransactionState())
    val state = _state.asStateFlow()

    // Used to send one-time events to the UI (like "Saved Successfully" or "Error")
    private val _eventFlow = MutableSharedFlow<UiEvent>()
    val eventFlow = _eventFlow.asSharedFlow()

    fun onEvent(event: AddTransactionEvent) {
        when (event) {
            is AddTransactionEvent.EnteredTitle -> _state.update { it.copy(title = event.value) }
            is AddTransactionEvent.EnteredAmount -> _state.update { it.copy(amount = event.value) }
            is AddTransactionEvent.ChangeType -> _state.update { it.copy(type = event.value) }
            is AddTransactionEvent.SaveTransaction -> saveTransaction()
        }
    }

    private fun saveTransaction() {
        viewModelScope.launch {
            try {
                val amount = _state.value.amount.toDoubleOrNull() ?: 0.0
                addTransactionUseCase(
                    Transaction(
                        title = _state.value.title,
                        amount = amount,
                        date = System.currentTimeMillis(),
                        type = _state.value.type,
                        category = _state.value.category
                    )
                )
                _eventFlow.emit(UiEvent.SaveTransaction)
            } catch (e: InvalidTransactionException) {
                _eventFlow.emit(UiEvent.ShowSnackbar(e.message ?: "Could not save transaction"))
            }
        }
    }

    sealed class UiEvent {
        data object SaveTransaction : UiEvent()
        data class ShowSnackbar(val message: String) : UiEvent()
    }
}

// Events the UI sends to the ViewModel
sealed class AddTransactionEvent {
    data class EnteredTitle(val value: String) : AddTransactionEvent()
    data class EnteredAmount(val value: String) : AddTransactionEvent()
    data class ChangeType(val value: TransactionType) : AddTransactionEvent()
    data object SaveTransaction : AddTransactionEvent()
}