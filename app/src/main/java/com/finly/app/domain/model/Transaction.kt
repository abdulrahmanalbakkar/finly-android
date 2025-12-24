package com.finly.app.domain.model

import java.util.Date

// This is our pure data model.
// It creates the rules for what a Transaction looks like in our app.

data class Transaction(
    val id: Int = 0,             // Unique ID for the database
    val title: String,           // e.g., "Groceries"
    val amount: Double,          // e.g., 50.0
    val date: Long,              // Stored as timestamp (simpler for databases)
    val type: TransactionType,   // Income or Expense
    val category: String,        // e.g., "Food", "Salary"
    val currencyCode: String = "USD" // Currency code for this transaction
)

// An Enum to strictly define the type of money flow
enum class TransactionType {
    INCOME,
    EXPENSE
}