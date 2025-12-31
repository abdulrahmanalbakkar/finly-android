package com.finly.app.domain.usecase

import com.finly.app.domain.model.Transaction
import com.finly.app.domain.repository.TransactionRepository
import javax.inject.Inject

/**
 * Use case for soft-deleting a transaction.
 *
 * Moves a transaction to the "Deleted Items" list.
 * The transaction can be restored or permanently deleted later.
 *
 * @property repository The transaction data source.
 */
class DeleteTransactionUseCase @Inject constructor(
    private val repository: TransactionRepository
) {
    /**
     * Soft deletes the specified transaction.
     *
     * @param transaction The transaction to move to trash.
     */
    suspend operator fun invoke(transaction: Transaction) {
        repository.softDeleteTransaction(transaction)
    }
}