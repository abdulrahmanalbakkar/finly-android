package com.finly.app.presentation.home

import com.finly.app.domain.model.Currency
import com.finly.app.domain.model.Transaction

/**
 * Represents the balance summary for a single currency.
 */
data class CurrencyBalance(
    val currency: Currency,
    val income: Double,
    val expense: Double,
    val balance: Double
)

data class HomeState(
    val transactions: List<Transaction> = emptyList(),
    val currencyBalances: List<CurrencyBalance> = emptyList(), // Per-currency balances
    val defaultCurrency: Currency? = null,
    val selectedCurrencyFilter: String? = null
)