package com.finly.app.domain.usecase

import com.finly.app.domain.model.Transaction
import com.finly.app.domain.repository.TransactionRepository
import javax.inject.Inject

/**
 * Use case for retrieving a single transaction by ID.
 *
 * Used when editing an existing transaction to load its
 * current values into the form.
 *
 * @property repository The transaction data source.
 */
class GetTransactionUseCase @Inject constructor(
    private val repository: TransactionRepository
) {
    /**
     * Fetches a transaction by its unique ID.
     *
     * @param id The transaction ID to look up.
     * @return The transaction if found, null otherwise.
     */
    suspend operator fun invoke(id: Int): Transaction? {
        return repository.getTransactionById(id)
    }
}
