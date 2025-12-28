package com.finly.app.domain.repository

import com.finly.app.domain.model.Transaction
import kotlinx.coroutines.flow.Flow

interface TransactionRepository {
    fun getTransactions(): Flow<List<Transaction>>

    suspend fun insertTransaction(transaction: Transaction)

    suspend fun deleteTransaction(transaction: Transaction)

    suspend fun getTransactionById(id: Int): Transaction?

    suspend fun getCategoryUsageCount(category: String, type: com.finly.app.domain.model.TransactionType): Int
}