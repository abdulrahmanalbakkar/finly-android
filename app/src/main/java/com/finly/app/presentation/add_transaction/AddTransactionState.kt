package com.finly.app.presentation.add_transaction

import com.finly.app.domain.model.Category
import com.finly.app.domain.model.TransactionType

data class AddTransactionState(
    val title: String = "",
    val amount: String = "", // String because text fields output Strings
    val type: TransactionType = TransactionType.EXPENSE,
    val category: String = "General",
    val categories: List<Category> = emptyList(),
    val isLoading: Boolean = false
)