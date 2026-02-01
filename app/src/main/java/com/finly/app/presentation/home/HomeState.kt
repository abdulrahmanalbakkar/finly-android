package com.finly.app.presentation.home

import com.finly.app.domain.model.Category
import com.finly.app.domain.model.Currency
import com.finly.app.domain.model.PeriodSelection
import com.finly.app.domain.model.PeriodType
import com.finly.app.domain.model.SortOption
import com.finly.app.domain.model.Transaction
import com.finly.app.domain.model.TransactionType

/**
 * Aggregated financial summary for a single currency.
 *
 * Used to display balance cards on the home screen, showing
 * total income, expenses, and net balance for each currency.
 *
 * @property currency The currency this balance represents.
 * @property income Total income amount in this currency.
 * @property expense Total expense amount in this currency.
 * @property balance Net balance (income - expense).
 */
data class CurrencyBalance(
    val currency: Currency,
    val income: Double,
    val expense: Double,
    val balance: Double
)

/**
 * Current state of transaction filters.
 *
 * Applied to the transaction list to show only matching items.
 * All filters are combined with AND logic.
 *
 * @property query Text search query for title/category matching.
 * @property types Filter by transaction types. Empty means show all.
 * @property categories Filter by category names. Empty means show all.
 * @property amountRange Optional amount range filter (min, max values).
 */
data class TransactionFilterState(
    val query: String = "",
    val types: Set<TransactionType> = emptySet(),
    val categories: Set<String> = emptySet(),
    val amountRange: Pair<Double?, Double?> = null to null
)

/**
 * UI state for the Home screen.
 *
 * Contains all data needed to render the home screen including
 * the transaction list, balance summaries, and filter state.
 *
 * @property transactions Filtered list of transactions to display.
 * @property currencyBalances Balance summaries for each currency.
 * @property defaultCurrency User's primary currency (shown first).
 * @property selectedCurrencyFilter Currently selected currency tab, or null for all.
 * @property filterState Current filter criteria applied to transactions.
 * @property availableCategories All categories with type info for the filter sheet.
 * @property isLoading True while initial data is being loaded from database.
 * @property filteredIncome Total income of filtered transactions.
 * @property filteredExpense Total expense of filtered transactions.
 * @property hasActiveFilters True if any filter is currently active.
 * @property selectedPeriod Current period selection for date filtering.
 * @property periodBoundaries Start and end timestamps of current period.
 * @property periodLabel User-friendly label for the balance card title.
 */
data class HomeState(
    val transactions: List<Transaction> = emptyList(),
    val currencyBalances: List<CurrencyBalance> = emptyList(),
    val defaultCurrency: Currency? = null,
    val selectedCurrencyFilter: String? = null,
    val filterState: TransactionFilterState = TransactionFilterState(),
    val availableCategories: List<Category> = emptyList(),
    val sortOption: SortOption = SortOption.NEWEST,
    val isLoading: Boolean = true,
    val filteredIncome: Double = 0.0,
    val filteredExpense: Double = 0.0,
    val hasActiveFilters: Boolean = false,
    val showSwipeDeleteHint: Boolean = false,
    val showFabSpotlight: Boolean = false,
    val selectedPeriod: PeriodSelection = PeriodSelection.SpecificPeriod(0),
    val periodBoundaries: Pair<Long, Long>? = null,
    val previousPeriodBoundaries: Pair<Long, Long>? = null,
    val periodType: PeriodType = PeriodType.MONTHLY,
    val periodStartDayOfMonth: Int = 1,
    val periodStartDayOfWeek: Int = 1,
    val periodLength: Int = 14,
    val periodAnchorDate: Long? = null,
    val periodLabel: String = "",
    val isSelectionMode: Boolean = false,
    val selectedTransactionIds: Set<Int> = emptySet()
)