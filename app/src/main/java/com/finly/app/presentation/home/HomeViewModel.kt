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
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    getTransactionsUseCase: GetTransactionsUseCase,
    userPreferencesRepository: UserPreferencesRepository,
    private val deleteTransactionUseCase: DeleteTransactionUseCase
) : ViewModel() {

    // Combine transactions with user preferences to get currency balances
    val state: StateFlow<HomeState> = combine(
        getTransactionsUseCase(),
        userPreferencesRepository.getUserPreferences()
    ) { list, prefs ->
        val defaultCurrency = CurrencyConstants.getCurrencyByCode(prefs.defaultCurrencyCode)
        
        // Group transactions by currency code and calculate balances
        val currencyBalances = list
            .groupBy { it.currencyCode }
            .mapNotNull { (currencyCode, transactions) ->
                val currency = CurrencyConstants.getCurrencyByCode(currencyCode) ?: return@mapNotNull null
                val income = transactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
                val expense = transactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
                CurrencyBalance(
                    currency = currency,
                    income = income,
                    expense = expense,
                    balance = income - expense
                )
            }
            .sortedByDescending { it.currency.code == prefs.defaultCurrencyCode } // Default currency first

        HomeState(
            transactions = list,
            currencyBalances = currencyBalances,
            defaultCurrency = defaultCurrency
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeState()
    )

    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            deleteTransactionUseCase(transaction)
        }
    }
}