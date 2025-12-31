package com.finly.app.domain.usecase

import com.finly.app.domain.repository.TransactionRepository
import javax.inject.Inject

/**
 * Use case for permanently deleting all soft-deleted transactions.
 *
 * Empties the "Deleted Items" list by removing all transactions
 * that were previously soft-deleted. This action cannot be undone.
 *
 * @property repository The transaction data source.
 */
class PermanentlyDeleteAllTransactionsUseCase @Inject constructor(
    private val repository: TransactionRepository
) {
    /**
     * Permanently deletes all soft-deleted transactions.
     */
    suspend operator fun invoke() {
        repository.permanentlyDeleteAllDeleted()
    }
}
