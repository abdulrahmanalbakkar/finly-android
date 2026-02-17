package com.finly.app.data.repository

import com.finly.app.data.local.dao.TransactionDao
import com.finly.app.data.local.entity.toDomain
import com.finly.app.data.local.entity.toEntity
import com.finly.app.domain.model.Transaction
import com.finly.app.domain.model.TransactionType
import com.finly.app.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TransactionRepositoryImpl(
    private val dao: TransactionDao
) : TransactionRepository {

    override fun getTransactions(): Flow<List<Transaction>> {
        // We map the Database Entities to Domain Models here
        return dao.getAllTransactions().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun insertTransaction(transaction: Transaction) {
        dao.insertTransaction(transaction.toEntity())
    }

    override suspend fun deleteTransaction(transaction: Transaction) {
        dao.deleteTransaction(transaction.toEntity())
    }

    override suspend fun getTransactionById(id: Int): Transaction? {
        return dao.getTransactionById(id)?.toDomain()
    }

    override suspend fun getCategoryUsageCount(category: String, type: TransactionType): Int {
        return dao.countTransactionsByCategory(category, type.name)
    }

    override suspend fun updateCategoryName(oldName: String, newName: String, type: TransactionType) {
        dao.updateCategoryName(oldName, newName, type.name)
    }

    override suspend fun getAllTransactionsOneShot(): List<Transaction> {
        return dao.getAllTransactionsOneShot().map { it.toDomain() }
    }

    override suspend fun getTotalTransactionCount(): Int {
        return dao.getTotalTransactionCount()
    }

    override suspend fun insertAll(transactions: List<Transaction>) {
        dao.insertAll(transactions.map { it.toEntity() })
    }

    // ========== Soft Delete Methods ==========

    override suspend fun softDeleteTransaction(transaction: Transaction) {
        dao.softDeleteTransaction(transaction.id)
    }

    override fun getDeletedTransactions(): Flow<List<Transaction>> {
        return dao.getDeletedTransactions().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun restoreTransaction(transaction: Transaction) {
        dao.restoreTransaction(transaction.id)
    }

    override suspend fun permanentlyDeleteAllDeleted() {
        dao.permanentlyDeleteAllDeleted()
    }

    override suspend fun restoreAllDeleted() {
        dao.restoreAllDeleted()
    }

    override suspend fun deleteAllTransactions() {
        dao.deleteAllTransactions()
    }
}
