package com.finly.app.domain.repository

import com.finly.app.domain.model.Category
import com.finly.app.domain.model.TransactionType
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for category data operations.
 *
 * Provides abstraction over the data source for categories,
 * following the Repository pattern for clean architecture.
 * Categories are used to organize transactions into groups.
 *
 * @see com.finly.app.data.repository.CategoryRepositoryImpl
 */
interface CategoryRepository {
    
    /**
     * Observes categories for a specific transaction type.
     *
     * Returns a Flow that emits the category list whenever
     * categories are added, updated, or deleted.
     *
     * @param type Filter by INCOME or EXPENSE categories.
     * @return Flow emitting list of categories, ordered by sortOrder.
     */
    fun getCategories(type: TransactionType): Flow<List<Category>>

    /**
     * Inserts a new category into the database.
     *
     * @param category The category to insert.
     */
    suspend fun insertCategory(category: Category)

    /**
     * Updates an existing category's properties.
     *
     * @param category The category with updated values.
     */
    suspend fun updateCategory(category: Category)

    /**
     * Permanently deletes a category from the database.
     *
     * Note: Default categories (isDefault = true) should not be deleted.
     * Consider checking [TransactionRepository.getCategoryUsageCount] first.
     *
     * @param category The category to delete.
     */
    suspend fun deleteCategory(category: Category)

    /**
     * Retrieves all categories as a one-time snapshot.
     *
     * Unlike [getCategories], this doesn't observe changes
     * and returns both INCOME and EXPENSE categories.
     * Used for backup operations.
     *
     * @return List of all categories.
     */
    suspend fun getAllCategoriesOneShot(): List<Category>

    /** Returns count of custom (non-default) categories. */
    suspend fun getCustomCategoryCount(): Int

    /**
     * Bulk inserts multiple categories.
     *
     * Uses REPLACE conflict strategy for each category.
     * Used primarily for restore operations from backup.
     *
     * @param categories List of categories to insert.
     */
    suspend fun insertAll(categories: List<Category>)

    /**
     *  Returns the highest sortOrder for a given category type.
     *
     * @param type TransactionType.INCOME or TransactionType.EXPENSE.
     */
    suspend fun getMaxSortOrder(type: TransactionType): Int?

    /** Deletes all custom (non-default) categories. */
    suspend fun deleteAllCustomCategories()
}
