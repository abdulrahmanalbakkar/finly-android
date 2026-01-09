package com.finly.app.presentation.add_transaction

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finly.app.R
import com.finly.app.common.CurrencyConstants
import com.finly.app.domain.model.Transaction
import com.finly.app.domain.model.TransactionType
import com.finly.app.domain.repository.UserPreferencesRepository
import com.finly.app.domain.usecase.AddTransactionUseCase
import com.finly.app.domain.usecase.DeleteTransactionUseCase
import com.finly.app.domain.usecase.GetCategoriesUseCase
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
import kotlinx.coroutines.sync.Mutex
import java.util.Calendar
import javax.inject.Inject

/**
 * ViewModel for the Add/Edit Transaction screen.
 *
 * Manages the transaction form state and handles creating,
 * updating, and deleting transactions.
 *
 * Key responsibilities:
 * - Populate form fields when editing existing transaction
 * - Load available categories and currencies
 * - Validate transaction data before saving
 * - Auto-save last used currency and category as defaults
 *
 * @property addTransactionUseCase Validates and saves transactions.
 * @property getTransactionUseCase Loads existing transaction for editing.
 * @property deleteTransactionUseCase Removes transactions.
 * @property getCategoriesUseCase Provides available categories.
 * @property userPreferencesRepository Manages default selections.
 * @property savedStateHandle Provides navigation arguments (transactionId).
 */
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
    private val saveMutex = Mutex()

    init {
        val transactionId = savedStateHandle.get<Int>("transactionId")
        if (transactionId != null && transactionId != -1) {
            currentTransactionId = transactionId
            _state.update { it.copy(isEditing = true) }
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
                // Extract hour and minute from saved timestamp
                val calendar = Calendar.getInstance().apply {
                    timeInMillis = txn.date
                }
                val savedHour = calendar.get(Calendar.HOUR_OF_DAY)
                val savedMinute = calendar.get(Calendar.MINUTE)
                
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
                        selectedDate = txn.date,
                        selectedHour = savedHour,
                        selectedMinute = savedMinute,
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
                    val currentSelection = state.selectedCurrencyCode
                    val isCurrentSelectionAvailable = prefs.favoriteCurrencyCodes.contains(currentSelection)
                    
                    // Use default if: nothing selected yet (new transaction), or current selection was removed
                    val targetSelection = if (currentTransactionId == null && (currentSelection.isEmpty() || !isCurrentSelectionAvailable)) 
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
                                       ?: relevantCategories.lastOrNull()
                        
                        state.copy(
                            type = newType,
                            category = defaultCat?.name ?: ""
                        )
                    }
                }
            }
            is AddTransactionEvent.SelectCategory -> {
                // Prioritize finding the category in the current type to prevent unwanted switching
                val currentType = _state.value.type
                val selectedName = event.value
                
                val categoryInCurrentType = _state.value.categories.find { 
                    it.name == selectedName && it.type == currentType 
                }

                // If found in current type, use current type. Otherwise, fallback to whatever type matches (e.g. searching/filtering)
                val targetType = categoryInCurrentType?.type 
                    ?: _state.value.categories.find { it.name == selectedName }?.type 
                    ?: currentType

                _state.update { 
                    it.copy(
                        category = selectedName,
                        type = targetType 
                    ) 
                }
            }
            is AddTransactionEvent.SelectCurrency -> _state.update { it.copy(selectedCurrencyCode = event.value) }
            is AddTransactionEvent.SelectDate -> _state.update { it.copy(selectedDate = event.value) }
            is AddTransactionEvent.SelectTime -> _state.update { it.copy(selectedHour = event.hour, selectedMinute = event.minute) }
            is AddTransactionEvent.SaveTransaction -> saveTransaction(event.focusedField)
            is AddTransactionEvent.DeleteTransaction -> deleteTransaction()
            is AddTransactionEvent.ToggleFavoriteCurrency -> {
                viewModelScope.launch {
                    userPreferencesRepository.toggleFavoriteCurrency(event.value)
                }
            }
        }
    }

    private fun loadCategories() {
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
                                       ?: allCategories.lastOrNull { it.type == TransactionType.EXPENSE }
                                       ?: allCategories.lastOrNull()
                         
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

    /**
     * Resets saving state and unlocks the mutex.
     * Call this when validation fails or an error occurs during save.
     */
    private fun resetSavingState() {
        _state.update { it.copy(isSaving = false) }
        if (saveMutex.isLocked) saveMutex.unlock()
    }

    private fun saveTransaction(focusedField: FocusedField = FocusedField.NONE) {
        // Immediate guard on main thread
        if (_state.value.isSaving || !saveMutex.tryLock()) return

        // Synchronous state update to disable UI immediately
        _state.update { it.copy(isSaving = true) }
        
        viewModelScope.launch {
            try {
                // Focus-based validation
                if (focusedField == FocusedField.AMOUNT && _state.value.amount.isEmpty()) {
                    resetSavingState()
                    _eventFlow.emit(UiEvent.ShowSnackbarRes(R.string.error_empty_amount))
                    _eventFlow.emit(UiEvent.FocusAmountField)
                    return@launch
                }
                if (focusedField == FocusedField.DESCRIPTION && _state.value.title.isBlank()) {
                    resetSavingState()
                    _eventFlow.emit(UiEvent.ShowSnackbarRes(R.string.error_empty_description))
                    _eventFlow.emit(UiEvent.FocusDescriptionField)
                    return@launch
                }
                
                // Fallback / Standard validation
                val amount = _state.value.amount.toDoubleOrNull()
                if (amount == null && (_state.value.amount.isEmpty() || focusedField == FocusedField.AMOUNT)) {
                     // If amount is strictly invalid/empty and we are focused on it OR it's just general save
                     // Actually use case will handle `InvalidAmountException` which maps to `invalid_amount`.
                     // We might want to catch empty amount specifically if we want specific error.
                     if (_state.value.amount.isEmpty()) {
                         resetSavingState()
                         _eventFlow.emit(UiEvent.ShowSnackbarRes(R.string.error_empty_amount))
                         _eventFlow.emit(UiEvent.FocusAmountField)
                         return@launch
                     }
                }

                val amountVal = amount ?: 0.0
                
                // Combine date and time into final timestamp
                val finalTimestamp = Calendar.getInstance().apply {
                    timeInMillis = _state.value.selectedDate
                    set(Calendar.HOUR_OF_DAY, _state.value.selectedHour)
                    set(Calendar.MINUTE, _state.value.selectedMinute)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis
                
                addTransactionUseCase(
                    Transaction(
                        id = currentTransactionId ?: 0, // 0 = Insert, ID = Update
                        title = _state.value.title,
                        amount = amountVal,
                        date = finalTimestamp,
                        type = _state.value.type,
                        category = _state.value.category,
                        currencyCode = _state.value.selectedCurrencyCode
                    )
                )
                
                // Auto-save last used currency as default
                userPreferencesRepository.setDefaultCurrency(_state.value.selectedCurrencyCode)

                // Auto-save last used category as default
                val currentCategoryName = _state.value.category
                val categoryObj = _state.value.categories.find { it.name == currentCategoryName && it.type == _state.value.type }
                if (categoryObj != null) {
                     userPreferencesRepository.setDefaultCategory(categoryObj.type, categoryObj.id)
                }
                
                _eventFlow.emit(UiEvent.SaveTransaction)
                // Note: We don't reset isSaving or unlock Mutex here because we are navigating away.
                // Keeping it locked prevents late duplicate clicks.
            } catch (e: InvalidTransactionException) {
                // Return to interactive state on error
                resetSavingState()

                when(e) {
                    is InvalidTransactionException.EmptyDescriptionException -> {
                        _eventFlow.emit(UiEvent.ShowSnackbarRes(R.string.error_empty_description))
                        _eventFlow.emit(UiEvent.FocusDescriptionField)
                    }
                    is InvalidTransactionException.InvalidAmountException -> {
                        _eventFlow.emit(UiEvent.ShowSnackbarRes(R.string.error_invalid_amount))
                        _eventFlow.emit(UiEvent.FocusAmountField)
                    }
                }
            } catch (e: Exception) {
                // General error handler to ensure we don't get stuck forever if something else fails
                resetSavingState()
                _eventFlow.emit(UiEvent.ShowSnackbar(e.message ?: "Unknown error"))
            }
        }
    }
    
    private fun deleteTransaction() {
        // Guard against multiple deletes or saves
        if (_state.value.isSaving || !saveMutex.tryLock()) return
        
        // Disable UI immediately
        _state.update { it.copy(isSaving = true) }

        viewModelScope.launch {
            try {
                currentTransactionId?.let { id ->
                    val transaction = getTransactionUseCase(id)
                    if (transaction != null) {
                        deleteTransactionUseCase(transaction)
                        _eventFlow.emit(UiEvent.DeleteTransactionSuccess(transaction.id))
                    } else {
                        // If for some reason transaction is gone, allow user to go back
                        resetSavingState()
                        onNavigateUp()
                    }
                }
            } catch (_: Exception) {
                resetSavingState()
            }
        }
    }

    private fun onNavigateUp() {
        viewModelScope.launch {
            _eventFlow.emit(UiEvent.SaveTransaction)
        }
    }

    /**
     * One-time UI events emitted by the ViewModel.
     * Consumed by the Composable to perform navigation or show snackbars.
     */
    sealed class UiEvent {
        /** Transaction saved successfully, navigate back. */
        data object SaveTransaction : UiEvent()
        /** Show snackbar with a plain text message. */
        data class ShowSnackbar(val message: String) : UiEvent()
        /** Show snackbar with a string resource message. */
        data class ShowSnackbarRes(val messageId: Int) : UiEvent()
        /** Request focus on the amount field. */
        data object FocusAmountField : UiEvent()
        /** Request focus on the description field. */
        data object FocusDescriptionField : UiEvent()
        /** Transaction deleted successfully, navigate to home. */
        data class DeleteTransactionSuccess(val transactionId: Int) : UiEvent()
    }
}

/**
 * User actions that can occur on the Add Transaction screen.
 * Processed by [AddTransactionViewModel.onEvent].
 */
sealed class AddTransactionEvent {
    /** User typed in the title/description field. */
    data class EnteredTitle(val value: String) : AddTransactionEvent()
    /** User typed in the amount field. */
    data class EnteredAmount(val value: String) : AddTransactionEvent()
    /** User switched between Income/Expense. */
    data class ChangeType(val value: TransactionType) : AddTransactionEvent()
    /** User selected a category from dropdown. */
    data class SelectCategory(val value: String) : AddTransactionEvent()
    /** User selected a currency from dropdown. */
    data class SelectCurrency(val value: String) : AddTransactionEvent()
    /** User selected a time from the time picker. */
    data class SelectTime(val hour: Int, val minute: Int) : AddTransactionEvent()
    /** User selected a date from the date picker. */
    data class SelectDate(val value: Long) : AddTransactionEvent()
    /** User toggled a currency in the currency picker sheet. */
    data class ToggleFavoriteCurrency(val value: String) : AddTransactionEvent()
    /** User pressed the save button. */
    data class SaveTransaction(val focusedField: FocusedField) : AddTransactionEvent()
    /** User pressed the delete button (edit mode only). */
    data object DeleteTransaction : AddTransactionEvent()
}

enum class FocusedField {
    NONE,
    AMOUNT,
    DESCRIPTION
}