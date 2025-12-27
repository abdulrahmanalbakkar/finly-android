package com.finly.app.domain.model

data class Category(
    val id: Int = 0,
    val name: String,
    val type: TransactionType, // INCOME or EXPENSE
    val isDefault: Boolean = false,
    val sortOrder: Int = 0
)