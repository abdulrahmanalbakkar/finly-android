package com.finly.app.domain.repository

import com.finly.app.domain.model.Transaction
import com.finly.app.domain.model.TransactionType
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for transaction data operations.
 *
 * Provides abstraction over the data source for transactions,
 * following the Repository pattern for clean architecture.
 * The implementation handles Room database operations.
 *
 * @see com.finly.app.data.repository.TransactionRepositoryImpl
 */
interface TransactionRepository {
    
    /**
     * Observes all active (non-deleted) transactions as a reactive stream.
     *
     * Returns a Flow that emits the complete list whenever
     * any transaction is added, updated, or deleted.
     *
     * @return Flow emitting list of all active transactions, ordered by date descending.
     */
    fun getTransactions(): Flow<List<Transaction>>

    /**
     * Inserts a new transaction or updates an existing one.
     *
     * Uses REPLACE conflict strategy: if a transaction with the same ID
     * exists, it will be replaced with the new data.
     *
     * @param transaction The transaction to insert or update.
     */
    suspend fun insertTransaction(transaction: Transaction)

    /**
     * Permanently deletes a transaction from the database.
     *
     * @param transaction The transaction to delete.
     */
    suspend fun deleteTransaction(transaction: Transaction)

    /**
     * Retrieves a single transaction by its unique ID.
     *
     * @param id The transaction ID to look up.
     * @return The transaction if found, null otherwise.
     */
    suspend fun getTransactionById(id: Int): Transaction?

    /**
     * Counts how many active transactions use a specific category.
     *
     * Used to warn users before deleting a category that's in use.
     *
     * @param category The category name to search for.
     * @param type The transaction type (INCOME or EXPENSE).
     * @return Number of active transactions using this category.
     */
    suspend fun getCategoryUsageCount(category: String, type: TransactionType): Int

    /**
     * Updates the category name for all transactions matching the old name.
     *
     * @param oldName The current category name.
     * @param newName The new category name.
     * @param type The transaction type.
     */
    suspend fun updateCategoryName(oldName: String, newName: String, type: TransactionType)

    /**
     * Retrieves all active transactions as a one-time snapshot.
     *
     * Unlike [getTransactions], this doesn't observe changes.
     * Used for backup operations where we need all data at once.
     *
     * @return List of all active transactions.
     */
    suspend fun getAllTransactionsOneShot(): List<Transaction>

    /** Returns count of all transactions (active + deleted). */
    suspend fun getTotalTransactionCount(): Int

    /**
     * Bulk inserts multiple transactions.
     *
     * Uses REPLACE conflict strategy for each transaction.
     * Used primarily for restore operations from backup.
     *
     * @param transactions List of transactions to insert.
     */
    suspend fun insertAll(transactions: List<Transaction>)

    // ========== Soft Delete Methods ==========

    /**
     * Soft deletes a transaction (moves to trash).
     *
     * @param transaction The transaction to soft delete.
     */
    suspend fun softDeleteTransaction(transaction: Transaction)

    /**
     * Observes all soft-deleted transactions as a reactive stream.
     *
     * @return Flow emitting list of deleted transactions, ordered by date descending.
     */
    fun getDeletedTransactions(): Flow<List<Transaction>>

    /**
     * Restores a soft-deleted transaction (moves back from trash).
     *
     * @param transaction The transaction to restore.
     */
    suspend fun restoreTransaction(transaction: Transaction)

    /**
     * Permanently deletes all soft-deleted transactions.
     * Used for "Empty Trash" functionality.
     */
    suspend fun permanentlyDeleteAllDeleted()

    /**
     * Restores all soft-deleted transactions.
     * Used for "Restore All" functionality.
     */
    suspend fun restoreAllDeleted()

    /** Permanently deletes all transactions (active + deleted). */
    suspend fun deleteAllTransactions()
}
