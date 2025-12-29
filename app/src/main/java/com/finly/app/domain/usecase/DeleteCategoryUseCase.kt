package com.finly.app.domain.usecase

import com.finly.app.domain.model.Category
import com.finly.app.domain.repository.CategoryRepository
import javax.inject.Inject

/**
 * Use case for deleting a category.
 *
 * Permanently removes a category from the database.
 * Note: Default categories should not be deleted.
 *
 * @property repository The category data source.
 * @see GetCategoryUsageCountUseCase To check if category is in use before deleting.
 */
class DeleteCategoryUseCase @Inject constructor(
    private val repository: CategoryRepository
) {
    /**
     * Deletes the specified category.
     *
     * @param category The category to delete.
     */
    suspend operator fun invoke(category: Category) {
        repository.deleteCategory(category)
    }
}