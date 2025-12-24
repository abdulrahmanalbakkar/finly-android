package com.finly.app.domain.usecase

import com.finly.app.domain.model.Transaction
import com.finly.app.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetTransactionsUseCase @Inject constructor(
    private val repository: TransactionRepository
) {
    // We use invoke() so we can call the class like a function: getTransactions()
    operator fun invoke(): Flow<List<Transaction>> {
        return repository.getTransactions()
    }
}