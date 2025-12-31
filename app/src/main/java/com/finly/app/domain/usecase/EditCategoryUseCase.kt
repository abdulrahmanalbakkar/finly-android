package com.finly.app.domain.usecase

import com.finly.app.domain.model.Category
import com.finly.app.domain.repository.CategoryRepository
import com.finly.app.domain.repository.TransactionRepository
import javax.inject.Inject

/**
 * Use case for editing an existing category.
 *
 * Handles renaming a category and ensuring consistency by:
 * 1. Updating the category definition in the database.
 * 2. Updating all transactions referencing the old category name.
 *
 * @property categoryRepository For updating the category entity.
 * @property transactionRepository For cascading updates to transaction records.
 */
class EditCategoryUseCase @Inject constructor(
    private val categoryRepository: CategoryRepository,
    private val transactionRepository: TransactionRepository
) {
    /**
     * Renames a category and updates associated transactions.
     *
     * @param originalCategory The category before editing (contains the old name and ID).
     * @param newName The new name for the category.
     *
     * @throws IllegalArgumentException if the new name is blank.
     */
    suspend operator fun invoke(originalCategory: Category, newName: String) {
        val trimmedName = newName.trim()
        if (trimmedName.isBlank()) return

        // 1. Update the category itself
        val updatedCategory = originalCategory.copy(name = trimmedName)
        categoryRepository.updateCategory(updatedCategory)

        // 2. Update all transactions that used the old name
        if (originalCategory.name != trimmedName) {
            transactionRepository.updateCategoryName(
                oldName = originalCategory.name,
                newName = trimmedName,
                type = originalCategory.type
            )
        }
    }
}
