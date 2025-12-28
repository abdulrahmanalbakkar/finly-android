package com.finly.app.presentation.home

import com.finly.app.domain.model.Currency
import com.finly.app.domain.model.Transaction
import com.finly.app.domain.model.TransactionType

data class CurrencyBalance(
    val currency: Currency,
    val income: Double,
    val expense: Double,
    val balance: Double
)

data class TransactionFilterState(
    val query: String = "",
    val types: Set<TransactionType> = emptySet(), // Empty means ALL
    val categories: Set<String> = emptySet(),
    val dateRange: Pair<Long?, Long?> = null to null, // Start, End
    val amountRange: Pair<Double?, Double?> = null to null
)

data class HomeState(
    val transactions: List<Transaction> = emptyList(),
    val currencyBalances: List<CurrencyBalance> = emptyList(),
    val defaultCurrency: Currency? = null,
    val selectedCurrencyFilter: String? = null,

    // New Fields for Filtering
    val filterState: TransactionFilterState = TransactionFilterState(),
    val availableCategories: List<String> = emptyList()
)