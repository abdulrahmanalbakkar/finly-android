package com.finly.app.domain.usecase

import com.finly.app.domain.model.Transaction
import com.finly.app.domain.repository.TransactionRepository
import javax.inject.Inject

/**
 * Use case for adding or updating a transaction.
 *
 * Encapsulates the business logic for creating transactions,
 * including validation rules. Following Clean Architecture,
 * this separates domain logic from the UI and data layers.
 *
 * @property repository The transaction data source.
 */
class AddTransactionUseCase @Inject constructor(
    private val repository: TransactionRepository
) {
    /**
     * Validates and saves a transaction.
     *
     * @param transaction The transaction to save.
     * @throws InvalidTransactionException.EmptyDescriptionException if title is blank.
     * @throws InvalidTransactionException.InvalidAmountException if amount is <= 0.
     */
    @Throws(InvalidTransactionException::class)
    suspend operator fun invoke(transaction: Transaction) {
        if (transaction.title.isBlank()) {
            throw InvalidTransactionException.EmptyDescriptionException()
        }
        if (transaction.amount <= 0) {
            throw InvalidTransactionException.InvalidAmountException()
        }
        repository.insertTransaction(transaction)
    }
}

/**
 * Validation errors that can occur when creating a transaction.
 *
 * Used by [AddTransactionUseCase] to communicate validation
 * failures to the presentation layer.
 */
sealed class InvalidTransactionException : Exception() {
    /** Thrown when the transaction title/description is empty or blank. */
    class EmptyDescriptionException : InvalidTransactionException()
    
    /** Thrown when the transaction amount is zero or negative. */
    class InvalidAmountException : InvalidTransactionException() {
        private fun readResolve(): Any = InvalidAmountException()
    }
}