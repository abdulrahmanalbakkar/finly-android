package com.finly.app.domain.usecase

import com.finly.app.domain.model.TransactionType
import com.finly.app.domain.repository.TransactionRepository
import javax.inject.Inject

/**
 * Use case for counting transactions using a specific category.
 *
 * Used to warn users before deleting a category that has
 * associated transactions. Helps prevent accidental data loss.
 *
 * @property repository The transaction data source.
 */
class GetCategoryUsageCountUseCase @Inject constructor(
    private val repository: TransactionRepository
) {
    /**
     * Counts transactions using a specific category.
     *
     * @param categoryName The category name to search for.
     * @param type The transaction type (INCOME or EXPENSE).
     * @return Number of transactions using this category.
     */
    suspend operator fun invoke(categoryName: String, type: TransactionType): Int {
        return repository.getCategoryUsageCount(categoryName, type)
    }
}
