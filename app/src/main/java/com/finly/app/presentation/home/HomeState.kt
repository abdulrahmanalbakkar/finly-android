package com.finly.app.presentation.home

import com.finly.app.domain.model.Transaction

data class HomeState(
    val transactions: List<Transaction> = emptyList(),
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val balance: Double = 0.0
)