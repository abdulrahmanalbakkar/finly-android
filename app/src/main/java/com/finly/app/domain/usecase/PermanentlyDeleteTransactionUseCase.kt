package com.finly.app.domain.usecase

import com.finly.app.domain.model.Transaction
import com.finly.app.domain.repository.TransactionRepository
import javax.inject.Inject

/**
 * Use case for permanently deleting a transaction.
 *
 * Completely removes a transaction from the database.
 * This action cannot be undone.
 *
 * @property repository The transaction data source.
 */
class PermanentlyDeleteTransactionUseCase @Inject constructor(
    private val repository: TransactionRepository
) {
    /**
     * Permanently deletes the specified transaction.
     *
     * @param transaction The transaction to permanently delete.
     */
    suspend operator fun invoke(transaction: Transaction) {
        repository.deleteTransaction(transaction)
    }
}
