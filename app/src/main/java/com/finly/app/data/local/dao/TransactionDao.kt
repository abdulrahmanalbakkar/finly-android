package com.finly.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.finly.app.data.local.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for transaction database operations.
 *
 * Provides CRUD operations for the transactions table.
 * Uses Room annotations for SQL query generation.
 */
@Dao
interface TransactionDao {

    /**
     * Inserts or updates a transaction.
     * Uses REPLACE strategy: updates if ID exists, inserts otherwise.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionEntity)

    /** Permanently deletes a transaction from the database. */
    @Delete
    suspend fun deleteTransaction(transaction: TransactionEntity)

    /**
     * Observes all active (non-deleted) transactions ordered by date (newest first).
     * Returns a Flow that emits whenever the data changes.
     */
    @Query("SELECT * FROM transactions WHERE is_deleted = 0 ORDER BY date DESC")
    fun getAllTransactions(): Flow<List<TransactionEntity>>

    /** Retrieves a single transaction by ID. */
    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getTransactionById(id: Int): TransactionEntity?

    /**
     * Counts active transactions using a specific category.
     * Used to check category usage before deletion.
     */
    @Query("SELECT COUNT(*) FROM transactions WHERE category = :category AND type = :type AND is_deleted = 0")
    suspend fun countTransactionsByCategory(category: String, type: String): Int

    /**
     * Updates the category name for all transactions matching a specific category.
     * Used when a category is renamed to preserve data integrity.
     */
    @Query("UPDATE transactions SET category = :newName WHERE category = :oldName AND type = :type")
    suspend fun updateCategoryName(oldName: String, newName: String, type: String)

    /** Retrieves all active transactions as a one-time snapshot (for backup). */
    @Query("SELECT * FROM transactions WHERE is_deleted = 0")
    suspend fun getAllTransactionsOneShot(): List<TransactionEntity>

    /** Returns count of all transactions (active + deleted). */
    @Query("SELECT COUNT(*) FROM transactions")
    suspend fun getTotalTransactionCount(): Int

    /**
     * Bulk inserts transactions with REPLACE strategy.
     * Used for restore operations.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(transactions: List<TransactionEntity>)

    // ========== Soft Delete Methods ==========

    /**
     * Soft deletes a transaction by setting isDeleted to true.
     * The transaction moves to the "Deleted Items" list.
     */
    @Query("UPDATE transactions SET is_deleted = 1 WHERE id = :id")
    suspend fun softDeleteTransaction(id: Int)

    /**
     * Observes all soft-deleted transactions ordered by date (newest first).
     * Used for the "Deleted Items" screen.
     */
    @Query("SELECT * FROM transactions WHERE is_deleted = 1 ORDER BY date DESC")
    fun getDeletedTransactions(): Flow<List<TransactionEntity>>

    /**
     * Restores a soft-deleted transaction by setting isDeleted to false.
     */
    @Query("UPDATE transactions SET is_deleted = 0 WHERE id = :id")
    suspend fun restoreTransaction(id: Int)

    /**
     * Permanently deletes all soft-deleted transactions.
     * Used for "Empty Trash" functionality.
     */
    @Query("DELETE FROM transactions WHERE is_deleted = 1")
    suspend fun permanentlyDeleteAllDeleted()

    /** Permanently deletes all transactions (active + deleted). */
    @Query("DELETE FROM transactions")
    suspend fun deleteAllTransactions()

    /**
     * Restores all soft-deleted transactions.
     * Used for "Restore All" functionality.
     */
    @Query("UPDATE transactions SET is_deleted = 0 WHERE is_deleted = 1")
    suspend fun restoreAllDeleted()
}
