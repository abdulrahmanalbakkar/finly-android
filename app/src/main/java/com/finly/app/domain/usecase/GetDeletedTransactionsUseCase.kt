package com.finly.app.domain.usecase

import com.finly.app.domain.model.Transaction
import com.finly.app.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use case for retrieving all soft-deleted transactions.
 *
 * Returns a Flow that emits the list of deleted transactions
 * whenever the data changes.
 *
 * @property repository The transaction data source.
 */
class GetDeletedTransactionsUseCase @Inject constructor(
    private val repository: TransactionRepository
) {
    /**
     * Returns a Flow of deleted transactions.
     *
     * @return Flow emitting list of deleted transactions.
     */
    operator fun invoke(): Flow<List<Transaction>> {
        return repository.getDeletedTransactions()
    }
}
