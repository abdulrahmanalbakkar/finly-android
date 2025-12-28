package com.finly.app.domain.usecase

import com.finly.app.domain.model.TransactionType
import com.finly.app.domain.repository.TransactionRepository
import javax.inject.Inject

class GetCategoryUsageCountUseCase @Inject constructor(
    private val repository: TransactionRepository
) {
    suspend operator fun invoke(categoryName: String, type: TransactionType): Int {
        return repository.getCategoryUsageCount(categoryName, type)
    }
}
