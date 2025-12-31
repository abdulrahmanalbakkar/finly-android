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

    /** Deletes a transaction from the database. */
    @Delete
    suspend fun deleteTransaction(transaction: TransactionEntity)

    /**
     * Observes all transactions ordered by date (newest first).
     * Returns a Flow that emits whenever the data changes.
     */
    @Query("SELECT * FROM transactions ORDER BY date DESC")
    fun getAllTransactions(): Flow<List<TransactionEntity>>

    /** Retrieves a single transaction by ID. */
    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getTransactionById(id: Int): TransactionEntity?

    /**
     * Counts transactions using a specific category.
     * Used to check category usage before deletion.
     */
    @Query("SELECT COUNT(*) FROM transactions WHERE category = :category AND type = :type")
    suspend fun countTransactionsByCategory(category: String, type: String): Int

    /**
     * Updates the category name for all transactions matching a specific category.
     * Used when a category is renamed to preserve data integrity.
     */
    @Query("UPDATE transactions SET category = :newName WHERE category = :oldName AND type = :type")
    suspend fun updateCategoryName(oldName: String, newName: String, type: String)

    /** Retrieves all transactions as a one-time snapshot (for backup). */
    @Query("SELECT * FROM transactions")
    suspend fun getAllTransactionsOneShot(): List<TransactionEntity>

    /**
     * Bulk inserts transactions with REPLACE strategy.
     * Used for restore operations.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(transactions: List<TransactionEntity>)
}