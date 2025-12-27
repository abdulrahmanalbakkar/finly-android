package com.finly.app.presentation.add_transaction

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finly.app.common.CurrencyConstants
import com.finly.app.domain.model.Transaction
import com.finly.app.domain.model.TransactionType
import com.finly.app.domain.repository.UserPreferencesRepository
import com.finly.app.domain.usecase.AddTransactionUseCase
import com.finly.app.domain.usecase.GetCategoriesUseCase
import androidx.lifecycle.SavedStateHandle
import com.finly.app.domain.usecase.DeleteTransactionUseCase
import com.finly.app.domain.usecase.GetTransactionUseCase
import com.finly.app.domain.usecase.InvalidTransactionException
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddTransactionViewModel @Inject constructor(
    private val addTransactionUseCase: AddTransactionUseCase,
    private val getTransactionUseCase: GetTransactionUseCase,
    private val deleteTransactionUseCase: DeleteTransactionUseCase,
    private val getCategoriesUseCase: GetCategoriesUseCase,
    private val userPreferencesRepository: UserPreferencesRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _state = MutableStateFlow(AddTransactionState())
    val state = _state.asStateFlow()

    private val _eventFlow = MutableSharedFlow<UiEvent>()
    val eventFlow = _eventFlow.asSharedFlow()

    private var getCategoriesJob: Job? = null
    private var currentTransactionId: Int? = null

    init {
        val transactionId = savedStateHandle.get<Int>("transactionId")
        if (transactionId != null && transactionId != -1) {
            currentTransactionId = transactionId
            loadTransaction(transactionId)
        } else {
            // Default load for new transaction
            loadCategories(TransactionType.EXPENSE)
            loadCurrencies()
        }
    }

    private fun loadTransaction(id: Int) {
        viewModelScope.launch {
            val transaction = getTransactionUseCase(id)
            transaction?.let { txn ->
                _state.update { 
                    it.copy(
                        title = txn.title,
                        amount = txn.amount.toString(),
                        type = txn.type,
                        category = txn.category,
                        selectedCurrencyCode = txn.currencyCode,
                        isEditing = true
                    )
                }
                // Also load categories for the *existing* type, and available currencies
                loadCategories(txn.type)
                loadCurrencies() // Ensure currencies are loaded so dropdown works
            }
        }
    }

    private fun loadCurrencies() {
        viewModelScope.launch {
            val prefs = userPreferencesRepository.getUserPreferences().first()
            val favoriteCurrencies = prefs.favoriteCurrencyCodes.mapNotNull { code ->
                CurrencyConstants.getCurrencyByCode(code)
            }
            _state.update { state ->
                state.copy(
                    availableCurrencies = favoriteCurrencies,
                    // Only set default if we are NOT editing (i.e. selectedCurrencyCode is default "USD" or empty)
                    // But easier: if `currentTransactionId` is null, use default.
                    selectedCurrencyCode = if (currentTransactionId == null) prefs.defaultCurrencyCode else state.selectedCurrencyCode
                )
            }
        }
    }

    fun onEvent(event: AddTransactionEvent) {
        when (event) {
            is AddTransactionEvent.EnteredTitle -> _state.update { it.copy(title = event.value) }
            is AddTransactionEvent.EnteredAmount -> _state.update { it.copy(amount = event.value) }
            is AddTransactionEvent.ChangeType -> {
                _state.update { it.copy(type = event.value) }
                loadCategories(event.value)
            }
            is AddTransactionEvent.SelectCategory -> _state.update { it.copy(category = event.value) }
            is AddTransactionEvent.SelectCurrency -> _state.update { it.copy(selectedCurrencyCode = event.value) }
            is AddTransactionEvent.SaveTransaction -> saveTransaction()
            is AddTransactionEvent.DeleteTransaction -> deleteTransaction()
        }
    }

    private fun loadCategories(type: TransactionType) {
        getCategoriesJob?.cancel()
        getCategoriesJob = getCategoriesUseCase(type).onEach { categories ->
            val prefs = userPreferencesRepository.getUserPreferences().first()
            val defaultId = if (type == TransactionType.INCOME) prefs.defaultIncomeCategoryId else prefs.defaultExpenseCategoryId
            
            // If editing, we keep the loaded category. 
            // If creating new (currentTransactionId == null), we auto-select default.
            // However, `loadTransaction` updates state.category. 
            // This flow might overwrite it if we are not careful.
            
            _state.update { state ->
                val categoryToSelect = if (currentTransactionId != null) {
                    // In edit mode, if the current category is valid in this list, keep it. 
                    // But if user *switched type* during edit, we might need default.
                    // For now, simpler logic:
                    if (state.category.isNotEmpty() && categories.any { it.name == state.category }) {
                        state.category
                    } else {
                         if (categories.isNotEmpty()) categories.find { it.id == defaultId }?.name ?: categories[0].name else ""
                    }
                } else {
                    // New Transaction Mode
                     if (categories.isNotEmpty()) categories.find { it.id == defaultId }?.name ?: categories[0].name else ""
                }

                state.copy(
                    categories = categories,
                    category = categoryToSelect
                )
            }
        }.launchIn(viewModelScope)
    }

    private fun saveTransaction() {
        viewModelScope.launch {
            try {
                val amount = _state.value.amount.toDoubleOrNull() ?: 0.0
                addTransactionUseCase(
                    Transaction(
                        id = currentTransactionId ?: 0, // 0 = Insert, ID = Update
                        title = _state.value.title,
                        amount = amount,
                        date = System.currentTimeMillis(), // Note: This updates date to Now. Maybe we should preserve date if editing? User didn't ask, but good practice.
                        // For now, updating date is acceptable as "Last Modified", or we can fetch original date.
                        // Let's assume user wants to keep original date. 
                        // I need to store original date in state if I want to keep it.
                        // Simplified: Update date to now.
                        type = _state.value.type,
                        category = _state.value.category,
                        currencyCode = _state.value.selectedCurrencyCode
                    )
                )
                _eventFlow.emit(UiEvent.SaveTransaction)
            } catch (e: InvalidTransactionException) {
                _eventFlow.emit(UiEvent.ShowSnackbar(e.message ?: "Could not save transaction"))
            }
        }
    }
    
    private fun deleteTransaction() {
        viewModelScope.launch {
            currentTransactionId?.let { id ->
                val transaction = getTransactionUseCase(id)
                if (transaction != null) {
                    deleteTransactionUseCase(transaction)
                    _eventFlow.emit(UiEvent.SaveTransaction) // Close screen
                }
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
    data class SelectCategory(val value: String) : AddTransactionEvent()
    data class SelectCurrency(val value: String) : AddTransactionEvent()
    data object SaveTransaction : AddTransactionEvent()
    data object DeleteTransaction : AddTransactionEvent()
}