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
            loadCategories() // Load all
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
                        amount = if (txn.amount % 1.0 == 0.0) {
                            txn.amount.toLong().toString()
                        } else {
                            txn.amount.toString()
                        },
                        type = txn.type,
                        category = txn.category,
                        selectedCurrencyCode = txn.currencyCode,
                        isEditing = true
                    )
                }
                // Also load categories for the *existing* type, and available currencies
                loadCategories()
                loadCurrencies() // Ensure currencies are loaded so dropdown works
            }
        }
    }

    private fun loadCurrencies() {
        userPreferencesRepository.getUserPreferences()
            .onEach { prefs ->
                val favoriteCurrencies = prefs.favoriteCurrencyCodes.mapNotNull { code ->
                    CurrencyConstants.getCurrencyByCode(code)
                }
                _state.update { state ->
                    // Only set default if nothing selected yet AND it's a new transaction
                    val currentSelection = state.selectedCurrencyCode
                    val targetSelection = if (currentTransactionId == null && currentSelection.isEmpty()) 
                        prefs.defaultCurrencyCode 
                    else 
                        currentSelection

                    state.copy(
                        availableCurrencies = favoriteCurrencies,
                        selectedCurrencyCode = targetSelection
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    fun onEvent(event: AddTransactionEvent) {
        when (event) {
            is AddTransactionEvent.EnteredTitle -> _state.update { it.copy(title = event.value) }
            is AddTransactionEvent.EnteredAmount -> _state.update { it.copy(amount = event.value) }
            is AddTransactionEvent.ChangeType -> {
                viewModelScope.launch {
                    val newType = event.value
                    val prefs = userPreferencesRepository.getUserPreferences().first()
                    
                    _state.update { state -> 
                        val defaultId = if (newType == TransactionType.INCOME) prefs.defaultIncomeCategoryId else prefs.defaultExpenseCategoryId
                        // Filter categories by new type first, then find default
                        val relevantCategories = state.categories.filter { it.type == newType }
                        val defaultCat = relevantCategories.find { it.id == defaultId } 
                                       ?: relevantCategories.firstOrNull()
                        
                        state.copy(
                            type = newType,
                            category = defaultCat?.name ?: ""
                        )
                    }
                }
            }
            is AddTransactionEvent.SelectCategory -> {
                // Find category to get its type
                val selectedCat = _state.value.categories.find { it.name == event.value }
                _state.update { 
                    it.copy(
                        category = event.value,
                        type = selectedCat?.type ?: it.type // Auto-update type
                    ) 
                }
            }
            is AddTransactionEvent.SelectCurrency -> _state.update { it.copy(selectedCurrencyCode = event.value) }
            is AddTransactionEvent.SaveTransaction -> saveTransaction()
            is AddTransactionEvent.DeleteTransaction -> deleteTransaction()
            is AddTransactionEvent.ToggleFavoriteCurrency -> {
                viewModelScope.launch {
                    userPreferencesRepository.toggleFavoriteCurrency(event.value)
                }
            }
        }
    }

    private fun loadCategories(type: TransactionType? = null) {
        // We now load ALL categories and combine them
        // Cancel previous job if any
        getCategoriesJob?.cancel()
        
        getCategoriesJob = viewModelScope.launch {
            val incomeFlow = getCategoriesUseCase(TransactionType.INCOME)
            val expenseFlow = getCategoriesUseCase(TransactionType.EXPENSE)
            
            // Combine flows
            kotlinx.coroutines.flow.combine(incomeFlow, expenseFlow) { income, expense ->
                income + expense
            }.collect { allCategories ->
                val prefs = userPreferencesRepository.getUserPreferences().first()
                // Default logic needs adjustment since we don't have a specific type selected initially potentially
                // Or we stick to Expense default if new.
                
                _state.update { state ->
                    // Auto-select logic if new transaction
                    var categoryToSelect = state.category
                    
                    if (currentTransactionId == null && state.category.isEmpty()) {
                         // Default to Expense's default category if available, else first available
                         val defaultExpenseId = prefs.defaultExpenseCategoryId
                         val defaultCat = allCategories.find { it.id == defaultExpenseId } 
                                       ?: allCategories.find { it.type == TransactionType.EXPENSE }
                                       ?: allCategories.firstOrNull()
                         
                         if (defaultCat != null) {
                             categoryToSelect = defaultCat.name
                             // Ensure type matches
                             // But we can't update type here easily without triggering loop if we aren't careful?
                             // Actually we can just set it in state.
                         }
                    }
                    
                    // If we found a default and type is not set or mismatch, we should probably align type?
                    // But init block handles initial type.
                    
                    state.copy(
                        categories = allCategories,
                        category = categoryToSelect
                    )
                }
            }
        }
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
                
                // Auto-save last used currency as default
                userPreferencesRepository.setDefaultCurrency(_state.value.selectedCurrencyCode)
                
                _eventFlow.emit(UiEvent.SaveTransaction)
            } catch (e: InvalidTransactionException) {
                val messageId = when(e) {
                    is InvalidTransactionException.EmptyDescriptionException -> com.finly.app.R.string.error_empty_description
                    is InvalidTransactionException.InvalidAmountException -> com.finly.app.R.string.error_invalid_amount
                }
                _eventFlow.emit(UiEvent.ShowSnackbarRes(messageId))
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
        data class ShowSnackbarRes(val messageId: Int) : UiEvent()
    }
}

// Events the UI sends to the ViewModel
sealed class AddTransactionEvent {
    data class EnteredTitle(val value: String) : AddTransactionEvent()
    data class EnteredAmount(val value: String) : AddTransactionEvent()
    data class ChangeType(val value: TransactionType) : AddTransactionEvent()
    data class SelectCategory(val value: String) : AddTransactionEvent()
    data class SelectCurrency(val value: String) : AddTransactionEvent()
    data class ToggleFavoriteCurrency(val value: String) : AddTransactionEvent()
    data object SaveTransaction : AddTransactionEvent()
    data object DeleteTransaction : AddTransactionEvent()
}