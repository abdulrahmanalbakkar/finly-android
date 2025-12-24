package com.finly.app.domain.model

data class Category(
    val id: Int = 0,
    val name: String,
    val type: TransactionType // INCOME or EXPENSE
)