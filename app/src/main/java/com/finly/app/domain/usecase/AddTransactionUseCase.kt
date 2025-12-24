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
            throw InvalidTransactionException("The title of the transaction cannot be empty.")
        }
        if (transaction.amount <= 0) {
            throw InvalidTransactionException("The amount must be greater than 0.")
        }
        repository.insertTransaction(transaction)
    }
}

// A simple custom exception for our rules
class InvalidTransactionException(message: String) : Exception(message)