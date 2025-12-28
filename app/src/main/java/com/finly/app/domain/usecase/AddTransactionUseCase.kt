package com.finly.app.domain.usecase

import com.finly.app.domain.model.Transaction
import com.finly.app.domain.repository.TransactionRepository
import javax.inject.Inject

class AddTransactionUseCase @Inject constructor(
    private val repository: TransactionRepository
) {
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

// Sealed class for validation errors
sealed class InvalidTransactionException : Exception() {
    class EmptyDescriptionException : InvalidTransactionException()
    class InvalidAmountException : InvalidTransactionException() {
        private fun readResolve(): Any = InvalidAmountException()
    }
}