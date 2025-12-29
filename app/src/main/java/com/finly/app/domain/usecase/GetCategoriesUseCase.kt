package com.finly.app.domain.usecase

import com.finly.app.domain.model.Category
import com.finly.app.domain.model.TransactionType
import com.finly.app.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use case for observing categories by type.
 *
 * Returns a reactive Flow that automatically emits updates
 * whenever categories of the specified type change.
 *
 * @property repository The category data source.
 */
class GetCategoriesUseCase @Inject constructor(
    private val repository: CategoryRepository
) {
    /**
     * Retrieves categories for a specific transaction type.
     *
     * @param type Filter for INCOME or EXPENSE categories.
     * @return Flow emitting the filtered category list.
     */
    operator fun invoke(type: TransactionType): Flow<List<Category>> {
        return repository.getCategories(type)
    }
}