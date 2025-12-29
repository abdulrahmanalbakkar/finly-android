package com.finly.app.domain.usecase

import com.finly.app.domain.model.Category
import com.finly.app.domain.repository.CategoryRepository
import javax.inject.Inject

/**
 * Use case for adding a new category.
 *
 * Includes basic validation to prevent empty category names.
 *
 * @property repository The category data source.
 */
class AddCategoryUseCase @Inject constructor(
    private val repository: CategoryRepository
) {
    /**
     * Creates a new category if the name is valid.
     *
     * Silently returns without action if the name is blank.
     *
     * @param category The category to create.
     */
    suspend operator fun invoke(category: Category) {
        if (category.name.isBlank()) return
        repository.insertCategory(category)
    }
}