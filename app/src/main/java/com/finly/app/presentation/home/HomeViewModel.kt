package com.finly.app.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finly.app.common.CurrencyConstants
import com.finly.app.domain.model.Transaction
import com.finly.app.domain.model.TransactionType
import com.finly.app.domain.repository.UserPreferencesRepository
import com.finly.app.domain.usecase.DeleteTransactionUseCase
import com.finly.app.domain.usecase.GetTransactionsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    getTransactionsUseCase: GetTransactionsUseCase,
    userPreferencesRepository: UserPreferencesRepository,
    private val deleteTransactionUseCase: DeleteTransactionUseCase
) : ViewModel() {

    private val _selectedCurrencyFilter = MutableStateFlow<String?>(null)
    private val _filterState = MutableStateFlow(TransactionFilterState())

    val state: StateFlow<HomeState> = combine(
        getTransactionsUseCase(),
        userPreferencesRepository.getUserPreferences(),
        _selectedCurrencyFilter,
        _filterState
    ) { allTransactions, prefs, currencyFilter, filters ->

        val defaultCurrency = CurrencyConstants.getCurrencyByCode(prefs.defaultCurrencyCode)

        // 1. Calculate Balances (Always using ALL transactions for accurate totals)
        val currencyBalances = allTransactions
            .groupBy { it.currencyCode }
            .mapNotNull { (currencyCode, transactions) ->
                val currency = CurrencyConstants.getCurrencyByCode(currencyCode) ?: return@mapNotNull null
                val income = transactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
                val expense = transactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
                CurrencyBalance(currency, income, expense, income - expense)
            }
            .sortedByDescending { it.currency.code == prefs.defaultCurrencyCode }

        // 2. Get available categories for the filter sheet
        val allCategories = allTransactions.map { it.category }.distinct().sorted()

        // 3. Apply Filters to the transaction list
        var filteredList = allTransactions

        // Tab Filter (Currency)
        if (currencyFilter != null) {
            filteredList = filteredList.filter { it.currencyCode == currencyFilter }
        }

        // Search Query
        if (filters.query.isNotBlank()) {
            filteredList = filteredList.filter {
                it.title.contains(filters.query, ignoreCase = true) ||
                        it.category.contains(filters.query, ignoreCase = true)
            }
        }

        // Type Filter
        if (filters.types.isNotEmpty()) {
            filteredList = filteredList.filter { it.type in filters.types }
        }

        // Category Filter
        if (filters.categories.isNotEmpty()) {
            filteredList = filteredList.filter { it.category in filters.categories }
        }

        // Date Range
        val (start, end) = filters.dateRange
        if (start != null) filteredList = filteredList.filter { it.date >= start }
        if (end != null) filteredList = filteredList.filter { it.date <= end }

        HomeState(
            transactions = filteredList,
            currencyBalances = currencyBalances,
            defaultCurrency = defaultCurrency,
            selectedCurrencyFilter = currencyFilter,
            filterState = filters,
            availableCategories = allCategories
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeState()
    )

    fun onToggleCurrencyFilter(currencyCode: String) {
        _selectedCurrencyFilter.value = if (_selectedCurrencyFilter.value == currencyCode) null else currencyCode
    }

    // --- Filter Events ---

    fun onSearchQueryChanged(query: String) {
        _filterState.update { it.copy(query = query) }
    }

    fun onTypeFilterChanged(type: TransactionType) {
        _filterState.update {
            val newTypes = if (it.types.contains(type)) it.types - type else it.types + type
            it.copy(types = newTypes)
        }
    }

    fun onCategoryFilterChanged(category: String) {
        _filterState.update {
            val newCats = if (it.categories.contains(category)) it.categories - category else it.categories + category
            it.copy(categories = newCats)
        }
    }

    fun onDateRangeChanged(start: Long?, end: Long?) {
        _filterState.update { it.copy(dateRange = start to end) }
    }

    fun updateFilters(newState: TransactionFilterState) {
        _filterState.value = newState
    }

    // Helper to remove specific filter from Chips
    fun removeTypeFilter(type: TransactionType) = onTypeFilterChanged(type)
    fun removeCategoryFilter(cat: String) = onCategoryFilterChanged(cat)
    fun clearDateFilter() = onDateRangeChanged(null, null)

    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            deleteTransactionUseCase(transaction)
        }
    }
}