package com.finly.app.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finly.app.common.CurrencyConstants
import com.finly.app.domain.model.SortOption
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

/**
 * ViewModel for the Home screen.
 *
 * Manages the main dashboard displaying transactions and balance summaries.
 * Combines multiple data sources (transactions, preferences, filters) into
 * a single reactive UI state.
 *
 * Key responsibilities:
 * - Load and observe all transactions
 * - Calculate balance summaries per currency  
 * - Apply search and filter criteria
 * - Handle transaction deletion
 *
 * @property getTransactionsUseCase Provides observable transaction list.
 * @property userPreferencesRepository Provides user settings like default currency.
 * @property deleteTransactionUseCase Handles transaction deletion.
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    getTransactionsUseCase: GetTransactionsUseCase,
    userPreferencesRepository: UserPreferencesRepository,
    private val deleteTransactionUseCase: DeleteTransactionUseCase
) : ViewModel() {

    /** Currently selected currency tab filter. Null means show all currencies. */
    private val _selectedCurrencyFilter = MutableStateFlow<String?>(null)
    
    /** Current filter criteria from the filter sheet. */
    private val _filterState = MutableStateFlow(TransactionFilterState())
    
    private val _sortOption = MutableStateFlow(SortOption.NEWEST)

    /**
     * Combined UI state that reacts to changes in transactions,
     * preferences, and filters. Used by the Compose UI layer.
     */
    val state: StateFlow<HomeState> = combine(
        getTransactionsUseCase(),
        userPreferencesRepository.getUserPreferences(),
        _selectedCurrencyFilter,
        _filterState,
        _sortOption
    ) { allTransactions, prefs, currencyFilter, filters, sortOption ->

        val defaultCurrency = CurrencyConstants.getCurrencyByCode(prefs.defaultCurrencyCode)

        // Calculate balance summaries grouped by currency
        val currencyBalances = allTransactions
            .groupBy { it.currencyCode }
            .mapNotNull { (currencyCode, transactions) ->
                val currency = CurrencyConstants.getCurrencyByCode(currencyCode) ?: return@mapNotNull null
                val income = transactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
                val expense = transactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
                CurrencyBalance(currency, income, expense, income - expense)
            }
            .sortedByDescending { it.currency.code == prefs.defaultCurrencyCode }

        // Collect unique categories for the filter sheet
        val allCategories = allTransactions.map { it.category }.distinct().sorted()

        // Apply filter chain to transaction list
        var filteredList = allTransactions

        // Currency tab filter
        if (currencyFilter != null) {
            filteredList = filteredList.filter { it.currencyCode == currencyFilter }
        }

        // Text search filter
        if (filters.query.isNotBlank()) {
            filteredList = filteredList.filter {
                it.title.contains(filters.query, ignoreCase = true) ||
                        it.category.contains(filters.query, ignoreCase = true)
            }
        }

        // Transaction type filter
        if (filters.types.isNotEmpty()) {
            filteredList = filteredList.filter { it.type in filters.types }
        }

        // Category filter
        if (filters.categories.isNotEmpty()) {
            filteredList = filteredList.filter { it.category in filters.categories }
        }

        // Date range filter
        val (start, end) = filters.dateRange
        if (start != null) filteredList = filteredList.filter { it.date >= start }
        if (end != null) filteredList = filteredList.filter { it.date <= end }

        // Apply sorting
        filteredList = when (sortOption) {
            SortOption.NEWEST -> filteredList.sortedByDescending { it.date }
            SortOption.OLDEST -> filteredList.sortedBy { it.date }
            SortOption.HIGHEST_AMOUNT -> filteredList.sortedByDescending { it.amount }
            SortOption.LOWEST_AMOUNT -> filteredList.sortedBy { it.amount }
        }

        HomeState(
            transactions = filteredList,
            currencyBalances = currencyBalances,
            defaultCurrency = defaultCurrency,
            selectedCurrencyFilter = currencyFilter,
            filterState = filters,
            availableCategories = allCategories,
            sortOption = sortOption,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeState()
    )

    /**
     * Toggles the currency tab filter.
     * If already selected, clears the filter to show all currencies.
     */
    fun onToggleCurrencyFilter(currencyCode: String) {
        _selectedCurrencyFilter.value = if (_selectedCurrencyFilter.value == currencyCode) null else currencyCode
    }

    /** Updates the search query filter. */
    fun onSearchQueryChanged(query: String) {
        _filterState.update { it.copy(query = query) }
    }

    /** Toggles a transaction type in the filter. */
    fun onTypeFilterChanged(type: TransactionType) {
        _filterState.update {
            val newTypes = if (it.types.contains(type)) it.types - type else it.types + type
            it.copy(types = newTypes)
        }
    }

    /** Toggles a category in the filter. */
    fun onCategoryFilterChanged(category: String) {
        _filterState.update {
            val newCats = if (it.categories.contains(category)) it.categories - category else it.categories + category
            it.copy(categories = newCats)
        }
    }

    /** Sets the date range filter. Pass null to clear. */
    fun onDateRangeChanged(start: Long?, end: Long?) {
        _filterState.update { it.copy(dateRange = start to end) }
    }

    /** Replaces the entire filter state. Used when applying from filter sheet. */
    fun updateFilters(newState: TransactionFilterState) {
        _filterState.value = newState
    }

    /** Convenience method to remove a type filter from chips. */
    fun removeTypeFilter(type: TransactionType) = onTypeFilterChanged(type)
    
    /** Convenience method to remove a category filter from chips. */
    fun removeCategoryFilter(cat: String) = onCategoryFilterChanged(cat)
    
    /** Clears the date range filter. */
    fun clearDateFilter() = onDateRangeChanged(null, null)

    fun onSortOptionSelected(option: SortOption) {
        _sortOption.value = option
    }

    /** Permanently deletes a transaction. */
    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            deleteTransactionUseCase(transaction)
        }
    }
}