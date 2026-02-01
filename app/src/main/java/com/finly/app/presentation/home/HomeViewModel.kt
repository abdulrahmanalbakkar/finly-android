package com.finly.app.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finly.app.common.CurrencyConstants
import com.finly.app.common.PeriodUtils
import com.finly.app.domain.model.PeriodSelection
import com.finly.app.domain.model.PeriodType
import com.finly.app.domain.model.SortOption
import com.finly.app.domain.model.Transaction
import com.finly.app.domain.model.TransactionType
import com.finly.app.domain.repository.CategoryRepository
import com.finly.app.domain.repository.UserPreferencesRepository
import com.finly.app.domain.usecase.DeleteTransactionUseCase
import com.finly.app.domain.usecase.GetTransactionUseCase
import com.finly.app.domain.usecase.GetTransactionsUseCase
import com.finly.app.domain.usecase.RestoreTransactionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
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
 * - Handle transaction deletion with undo support
 *
 * @property getTransactionsUseCase Provides observable transaction list.
 * @property userPreferencesRepository Provides user settings like default currency.
 * @property deleteTransactionUseCase Handles transaction soft deletion.
 * @property restoreTransactionUseCase Handles transaction restoration (undo).
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    getTransactionsUseCase: GetTransactionsUseCase,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val deleteTransactionUseCase: DeleteTransactionUseCase,
    private val restoreTransactionUseCase: RestoreTransactionUseCase,
    private val getTransactionUseCase: GetTransactionUseCase,
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    /** Currently selected currency tab filter. Null means show all currencies. */
    private val _selectedCurrencyFilter = MutableStateFlow<String?>(null)
    
    /** Current filter criteria from the filter sheet. */
    private val _filterState = MutableStateFlow(TransactionFilterState())
    
    private val _sortOption = MutableStateFlow(SortOption.NEWEST)

    /** Currently selected transaction IDs for multi-select mode. */
    private val _selectedTransactionIds = MutableStateFlow<Set<Int>>(emptySet())

    /** Currently selected period for viewing transactions. */
    private val _selectedPeriod = MutableStateFlow<PeriodSelection>(PeriodSelection.SpecificPeriod(0))

    init {
        // Load saved period selection from preferences
        viewModelScope.launch {
            userPreferencesRepository.getUserPreferences().collect { prefs ->
                val savedPeriod = when (prefs.selectedPeriodSelection) {
                    "all_time" -> PeriodSelection.AllTime
                    else -> PeriodSelection.SpecificPeriod(0) // Always default to current period
                }
                // Only update if it's the first load (avoid overwriting user changes)
                if (_selectedPeriod.value is PeriodSelection.SpecificPeriod && 
                    (_selectedPeriod.value as PeriodSelection.SpecificPeriod).offset == 0 &&
                    _selectedPeriod.value != savedPeriod) {
                    _selectedPeriod.value = savedPeriod
                }
            }
        }
    }

    /** Last deleted transactions for undo functionality. */
    private val _lastDeletedTransactions = MutableStateFlow<List<Transaction>>(emptyList())
    val lastDeletedTransactions: StateFlow<List<Transaction>> = _lastDeletedTransactions.asStateFlow()

    /**
     * Combined UI state that reacts to changes in transactions,
     * preferences, and filters. Used by the Compose UI layer.
     */
    val state: StateFlow<HomeState> = combine(
        combine(
            getTransactionsUseCase(),
            userPreferencesRepository.getUserPreferences(),
            _selectedCurrencyFilter,
            _filterState,
            _sortOption,
            _selectedPeriod
        ) { values -> values },
        _selectedTransactionIds,
        combine(
            categoryRepository.getCategories(TransactionType.INCOME),
            categoryRepository.getCategories(TransactionType.EXPENSE)
        ) { income, expense -> income + expense }
    ) { values, selectedIds, allCategoryObjects ->
        val innerValues = values
        val allTransactions = innerValues[0] as List<Transaction>
        val prefs = innerValues[1] as com.finly.app.domain.model.UserPreferences
        val currencyFilter = innerValues[2] as String?
        val filters = innerValues[3] as TransactionFilterState
        val sortOption = innerValues[4] as SortOption
        val selectedPeriod = innerValues[5] as PeriodSelection

        val defaultCurrency = CurrencyConstants.getCurrencyByCode(prefs.defaultCurrencyCode)

        // Parse period type from preferences
        val periodType = when (prefs.periodType) {
            "weekly" -> PeriodType.WEEKLY
            "custom" -> PeriodType.CUSTOM
            else -> PeriodType.MONTHLY
        }

        // Calculate period boundaries based on selection
        val (periodBoundaries, periodLabel) = when (selectedPeriod) {
            is PeriodSelection.SpecificPeriod -> {
                val boundaries = PeriodUtils.calculatePeriodBoundaries(
                    periodType = periodType,
                    periodStartDayOfMonth = prefs.periodStartDayOfMonth,
                    periodStartDayOfWeek = prefs.periodStartDayOfWeek,
                    periodLength = prefs.periodLength,
                    periodAnchorDate = prefs.periodAnchorDate,
                    offset = selectedPeriod.offset
                )
                boundaries to PeriodUtils.getPeriodLabel(periodType, boundaries.first, boundaries.second)
            }
            is PeriodSelection.AllTime -> {
                null to ""
            }
            is PeriodSelection.CustomRange -> {
                val boundaries = selectedPeriod.start to selectedPeriod.end
                boundaries to PeriodUtils.formatPeriodRange(boundaries.first, boundaries.second)
            }
        }

        // Always calculate current period boundaries for the selector UI display
        val currentPeriodBoundaries = PeriodUtils.calculatePeriodBoundaries(
            periodType = periodType,
            periodStartDayOfMonth = prefs.periodStartDayOfMonth,
            periodStartDayOfWeek = prefs.periodStartDayOfWeek,
            periodLength = prefs.periodLength,
            periodAnchorDate = prefs.periodAnchorDate,
            offset = 0
        )

        // Calculate previous period boundaries for the selector UI
        val previousPeriodBoundaries = PeriodUtils.calculatePeriodBoundaries(
            periodType = periodType,
            periodStartDayOfMonth = prefs.periodStartDayOfMonth,
            periodStartDayOfWeek = prefs.periodStartDayOfWeek,
            periodLength = prefs.periodLength,
            periodAnchorDate = prefs.periodAnchorDate,
            offset = -1
        )

        // Filter transactions by period first (for balance calculation)
        val periodFilteredTransactions = if (periodBoundaries != null) {
            allTransactions.filter { it.date >= periodBoundaries.first && it.date <= periodBoundaries.second }
        } else {
            allTransactions
        }

        // Calculate balance summaries grouped by currency (using period-filtered data)
        val currencyBalances = periodFilteredTransactions
            .groupBy { it.currencyCode }
            .mapNotNull { (currencyCode, transactions) ->
                val currency = CurrencyConstants.getCurrencyByCode(currencyCode) ?: return@mapNotNull null
                val income = transactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
                val expense = transactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
                CurrencyBalance(currency, income, expense, income - expense)
            }
            .sortedByDescending { it.currency.code == prefs.defaultCurrencyCode }

        // Auto-clear currency filter if the selected currency no longer has any transactions
        val effectiveCurrencyFilter = if (currencyFilter != null && 
            currencyBalances.none { it.currency.code == currencyFilter }) {
            _selectedCurrencyFilter.value = null
            null
        } else {
            currencyFilter
        }

        // Categories are now passed from repository (with type info)
        // allCategoryObjects is already combined from INCOME and EXPENSE flows

        // Apply filter chain to transaction list (starting from period-filtered)
        var filteredList = periodFilteredTransactions

        // Currency tab filter
        if (effectiveCurrencyFilter != null) {
            filteredList = filteredList.filter { it.currencyCode == effectiveCurrencyFilter }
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

        // Amount range filter
        filters.amountRange.let { (min, max) ->
            if (min != null) {
                filteredList = filteredList.filter { it.amount >= min }
            }
            if (max != null) {
                filteredList = filteredList.filter { it.amount <= max }
            }
        }

        // Apply sorting
        filteredList = when (sortOption) {
            SortOption.NEWEST -> filteredList.sortedByDescending { it.date }
            SortOption.OLDEST -> filteredList.sortedBy { it.date }
            SortOption.HIGHEST_AMOUNT -> filteredList.sortedByDescending { it.amount }
            SortOption.LOWEST_AMOUNT -> filteredList.sortedBy { it.amount }
        }

        // Calculate filtered sums
        val filteredIncome = filteredList
            .filter { it.type == TransactionType.INCOME }
            .sumOf { it.amount }
        val filteredExpense = filteredList
            .filter { it.type == TransactionType.EXPENSE }
            .sumOf { it.amount }

        // Check if any filters are active (excluding period - that's always shown)
        val hasActiveFilters = currencyFilter != null ||
                filters.query.isNotBlank() ||
                filters.types.isNotEmpty() ||
                filters.categories.isNotEmpty() ||
                filters.amountRange.first != null ||
                filters.amountRange.second != null

        HomeState(
            transactions = filteredList,
            currencyBalances = currencyBalances,
            defaultCurrency = defaultCurrency,
            selectedCurrencyFilter = effectiveCurrencyFilter,
            filterState = filters,
            availableCategories = allCategoryObjects,
            sortOption = sortOption,
            isLoading = false,
            filteredIncome = filteredIncome,
            filteredExpense = filteredExpense,
            hasActiveFilters = hasActiveFilters,
            showSwipeDeleteHint = !prefs.hasShownSwipeDeleteHint && filteredList.isNotEmpty(),
            showFabSpotlight = !prefs.hasShownFabSpotlight && currencyBalances.isEmpty(),
            selectedPeriod = selectedPeriod,
            periodBoundaries = periodBoundaries,
            previousPeriodBoundaries = previousPeriodBoundaries,
            periodType = periodType,
            periodStartDayOfMonth = prefs.periodStartDayOfMonth,
            periodStartDayOfWeek = prefs.periodStartDayOfWeek,
            periodLength = prefs.periodLength,
            periodAnchorDate = prefs.periodAnchorDate,
            periodLabel = periodLabel,
            isSelectionMode = selectedIds.isNotEmpty(),
            selectedTransactionIds = selectedIds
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
        // Clear selection when filter changes to avoid confusion
        if (_selectedTransactionIds.value.isNotEmpty()) {
            clearSelection()
        }
    }

    /** Updates the search query filter. */
    fun onSearchQueryChanged(query: String) {
        _filterState.update { it.copy(query = query) }
        // Clear selection when search changes to avoid confusion
        if (_selectedTransactionIds.value.isNotEmpty()) {
            clearSelection()
        }
    }

    /** Toggles a transaction type in the filter. */
    fun onTypeFilterChanged(type: TransactionType) {
        _filterState.update {
            val newTypes = if (it.types.contains(type)) it.types - type else it.types + type
            it.copy(types = newTypes)
        }
        // Clear selection when type filter changes to avoid confusion
        if (_selectedTransactionIds.value.isNotEmpty()) {
            clearSelection()
        }
    }

    /** Toggles a category in the filter. */
    fun onCategoryFilterChanged(category: String) {
        _filterState.update {
            val newCats = if (it.categories.contains(category)) it.categories - category else it.categories + category
            it.copy(categories = newCats)
        }
        // Clear selection when category filter changes to avoid confusion
        if (_selectedTransactionIds.value.isNotEmpty()) {
            clearSelection()
        }
    }

    /** Updates the selected period for viewing transactions. */
    fun onPeriodSelected(period: PeriodSelection) {
        _selectedPeriod.value = period
        // Clear selection when period changes to avoid confusion
        if (_selectedTransactionIds.value.isNotEmpty()) {
            clearSelection()
        }
        // Persist AllTime and CurrentPeriod (offset 0); other offsets and CustomRange reset to current
        viewModelScope.launch {
            val selectionString = when (period) {
                is PeriodSelection.SpecificPeriod -> {
                    if (period.offset == 0) "current" else return@launch // Only save current period
                }
                is PeriodSelection.AllTime -> "all_time"
                is PeriodSelection.CustomRange -> return@launch // Don't persist CustomRange
            }
            userPreferencesRepository.setSelectedPeriodSelection(selectionString)
        }
    }

    /** Navigate to the previous period. */
    fun onNavigateToPreviousPeriod() {
        val currentPeriod = _selectedPeriod.value
        if (currentPeriod is PeriodSelection.SpecificPeriod) {
            _selectedPeriod.value = PeriodSelection.SpecificPeriod(currentPeriod.offset - 1)
        }
    }

    /** Navigate to the next period. */
    fun onNavigateToNextPeriod() {
        val currentPeriod = _selectedPeriod.value
        if (currentPeriod is PeriodSelection.SpecificPeriod) {
            _selectedPeriod.value = PeriodSelection.SpecificPeriod(currentPeriod.offset + 1)
        }
    }

    /** Replaces the entire filter state. Used when applying from filter sheet. */
    fun updateFilters(newState: TransactionFilterState) {
        _filterState.value = newState
        // Clear selection when filters are updated to avoid confusion
        if (_selectedTransactionIds.value.isNotEmpty()) {
            clearSelection()
        }
    }

    /** Convenience method to remove a type filter from chips. */
    fun removeTypeFilter(type: TransactionType) = onTypeFilterChanged(type)
    
    /** Convenience method to remove a category filter from chips. */
    fun removeCategoryFilter(cat: String) = onCategoryFilterChanged(cat)

    /** Clears the amount range filter. */
    fun clearAmountRangeFilter() {
        _filterState.update { it.copy(amountRange = null to null) }
    }

    /**
     * Calculates the number of transactions that would match
     * the given filter state. Used for live preview in filter sheet.
     */
    fun getFilteredTransactionCount(proposedFilter: TransactionFilterState): Int {
        val currentState = state.value
        var filtered = currentState.transactions

        // Re-apply filters from current state that are NOT in the proposed filter
        // (like currency filter which is separate from the filter sheet)
        
        // Apply proposed type filter
        if (proposedFilter.types.isNotEmpty()) {
            filtered = filtered.filter { it.type in proposedFilter.types }
        }
        
        // Apply proposed category filter
        if (proposedFilter.categories.isNotEmpty()) {
            filtered = filtered.filter { it.category in proposedFilter.categories }
        }
        
        // Apply proposed amount range filter
        proposedFilter.amountRange.let { (min, max) ->
            if (min != null) filtered = filtered.filter { it.amount >= min }
            if (max != null) filtered = filtered.filter { it.amount <= max }
        }
        
        return filtered.size
    }

    fun onSortOptionSelected(option: SortOption) {
        _sortOption.value = option
    }

    /** 
     * Soft deletes a single transaction and stores it for undo.
     */
    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            deleteTransactionUseCase(transaction)
            _lastDeletedTransactions.value = listOf(transaction)
        }
    }

    /**
     * Soft deletes all currently selected transactions.
     */
    fun deleteSelectedTransactions() {
        val selectedIds = _selectedTransactionIds.value
        if (selectedIds.isEmpty()) return

        val allTransactions = state.value.transactions
        val selectedTransactions = allTransactions.filter { it.id in selectedIds }

        viewModelScope.launch {
            selectedTransactions.forEach { deleteTransactionUseCase(it) }
            _lastDeletedTransactions.value = selectedTransactions
            clearSelection()
        }
    }

    /**
     * Restores the last deleted transaction(s) (undo action).
     */
    fun undoDelete() {
        val transactionsToRestore = _lastDeletedTransactions.value
        if (transactionsToRestore.isEmpty()) return

        viewModelScope.launch {
            transactionsToRestore.forEach { restoreTransactionUseCase(it) }
            _lastDeletedTransactions.value = emptyList()
        }
    }

    /**
     * Clears the last deleted transaction reference.
     * Called when snackbar is dismissed without undo.
     */
    fun clearLastDeleted() {
        _lastDeletedTransactions.value = emptyList()
    }

    /**
     * Marks the swipe-to-delete hint as shown.
     * Called after the hint animation completes.
     */
    fun onSwipeDeleteHintShown() {
        viewModelScope.launch {
            userPreferencesRepository.setSwipeDeleteHintShown()
        }
    }

    /**
     * Marks the FAB spotlight as shown.
     * Called when the user dismisses the spotlight overlay.
     */
    fun onFabSpotlightShown() {
        viewModelScope.launch {
            userPreferencesRepository.setFabSpotlightShown()
        }
    }

    /**
     * Handles a transaction that was deleted from another screen (e.g., Edit screen).
     * Loads the transaction and sets it as the last deleted for undo purposes.
     */
    fun onExternalTransactionDeleted(id: Int) {
        viewModelScope.launch {
            val transaction = getTransactionUseCase(id)
            if (transaction != null) {
                _lastDeletedTransactions.value = listOf(transaction)
            }
        }
    }

    /**
     * Starts multi-select mode with the given transaction selected.
     * Called when user long-presses a transaction.
     */
    fun onTransactionLongPress(transactionId: Int) {
        _selectedTransactionIds.value = setOf(transactionId)
    }

    /**
     * Toggles selection of a transaction in multi-select mode.
     */
    fun onTransactionSelectionToggle(transactionId: Int) {
        _selectedTransactionIds.update { currentIds ->
            if (currentIds.contains(transactionId)) {
                currentIds - transactionId
            } else {
                currentIds + transactionId
            }
        }
    }

    /**
     * Clears all selected transactions and exits selection mode.
     */
    fun clearSelection() {
        _selectedTransactionIds.value = emptySet()
    }

    /**
     * Selects all visible transactions.
     */
    fun selectAllTransactions() {
        val allIds = state.value.transactions.map { it.id }.toSet()
        _selectedTransactionIds.value = allIds
    }

    // Period settings methods (for inline period settings popup)

    fun setPeriodType(type: String) {
        viewModelScope.launch {
            userPreferencesRepository.setPeriodType(type)
        }
    }

    fun setPeriodStartDayOfMonth(day: Int) {
        viewModelScope.launch {
            userPreferencesRepository.setPeriodStartDayOfMonth(day)
        }
    }

    fun setPeriodStartDayOfWeek(day: Int) {
        viewModelScope.launch {
            userPreferencesRepository.setPeriodStartDayOfWeek(day)
        }
    }

    fun setPeriodAnchorDate(date: Long) {
        viewModelScope.launch {
            userPreferencesRepository.setPeriodAnchorDate(date)
        }
    }

    fun setPeriodLength(length: Int) {
        viewModelScope.launch {
            userPreferencesRepository.setPeriodLength(length)
        }
    }
}