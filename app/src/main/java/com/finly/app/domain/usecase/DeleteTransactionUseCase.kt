package com.finly.app.domain.usecase

import com.finly.app.domain.model.Transaction
import com.finly.app.domain.repository.TransactionRepository
import javax.inject.Inject

/**
 * Use case for deleting a transaction.
 *
 * Permanently removes a transaction from the database.
 * This action cannot be undone.
 *
 * @property repository The transaction data source.
 */
class DeleteTransactionUseCase @Inject constructor(
    private val repository: TransactionRepository
) {
    /**
     * Deletes the specified transaction.
     *
     * @param transaction The transaction to delete.
     */
    suspend operator fun invoke(transaction: Transaction) {
        repository.deleteTransaction(transaction)
    }
}