package com.finly.app.domain.usecase

import com.finly.app.domain.model.Transaction
import com.finly.app.domain.repository.TransactionRepository
import javax.inject.Inject

/**
 * Use case for restoring a soft-deleted transaction.
 *
 * Moves a transaction back from the "Deleted Items" list
 * to the active transactions list.
 *
 * @property repository The transaction data source.
 */
class RestoreTransactionUseCase @Inject constructor(
    private val repository: TransactionRepository
) {
    /**
     * Restores the specified transaction.
     *
     * @param transaction The transaction to restore.
     */
    suspend operator fun invoke(transaction: Transaction) {
        repository.restoreTransaction(transaction)
    }
}
