package com.finly.app.presentation.add_transaction

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finly.app.common.CurrencyConstants
import com.finly.app.domain.model.Transaction
import com.finly.app.domain.model.TransactionType
import com.finly.app.domain.repository.UserPreferencesRepository
import com.finly.app.domain.usecase.AddTransactionUseCase
import com.finly.app.domain.usecase.GetCategoriesUseCase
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
    private val getCategoriesUseCase: GetCategoriesUseCase,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _state = MutableStateFlow(AddTransactionState())
    val state = _state.asStateFlow()

    private val _eventFlow = MutableSharedFlow<UiEvent>()
    val eventFlow = _eventFlow.asSharedFlow()

    private var getCategoriesJob: Job? = null

    init {
        loadCategories(TransactionType.EXPENSE)
        loadCurrencies()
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
                    selectedCurrencyCode = prefs.defaultCurrencyCode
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
        }
    }

    private fun loadCategories(type: TransactionType) {
        getCategoriesJob?.cancel()
        getCategoriesJob = getCategoriesUseCase(type).onEach { categories ->
            val prefs = userPreferencesRepository.getUserPreferences().first()
            val defaultId = if (type == TransactionType.INCOME) prefs.defaultIncomeCategoryId else prefs.defaultExpenseCategoryId
            
            val initialCategory = if (categories.isNotEmpty()) {
                 categories.find { it.id == defaultId }?.name ?: categories[0].name
            } else ""

            _state.update { state ->
                state.copy(
                    categories = categories,
                    // Auto-select the user's default category, or the first one if not set/found
                    category = initialCategory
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
                        title = _state.value.title,
                        amount = amount,
                        date = System.currentTimeMillis(),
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
}