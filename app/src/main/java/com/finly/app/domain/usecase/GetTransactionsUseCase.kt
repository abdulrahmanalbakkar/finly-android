package com.finly.app.domain.usecase

import com.finly.app.domain.model.Transaction
import com.finly.app.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use case for observing all transactions.
 *
 * Returns a reactive Flow that automatically emits updates
 * whenever transactions change in the database.
 *
 * @property repository The transaction data source.
 */
class GetTransactionsUseCase @Inject constructor(
    private val repository: TransactionRepository
) {
    /**
     * Retrieves all transactions as an observable Flow.
     *
     * @return Flow emitting the complete transaction list, ordered by date.
     */
    operator fun invoke(): Flow<List<Transaction>> {
        return repository.getTransactions()
    }
}