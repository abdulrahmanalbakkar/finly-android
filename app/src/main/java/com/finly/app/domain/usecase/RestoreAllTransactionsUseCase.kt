package com.finly.app.domain.usecase

import com.finly.app.domain.repository.TransactionRepository
import javax.inject.Inject

/**
 * Use case for restoring all soft-deleted transactions.
 *
 * Moves all transactions from the "Deleted Items" list
 * back to the active transactions list.
 *
 * @property repository The transaction data source.
 */
class RestoreAllTransactionsUseCase @Inject constructor(
    private val repository: TransactionRepository
) {
    /**
     * Restores all soft-deleted transactions.
     */
    suspend operator fun invoke() {
        repository.restoreAllDeleted()
    }
}
