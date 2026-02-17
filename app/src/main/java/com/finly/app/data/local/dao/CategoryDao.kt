package com.finly.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.finly.app.data.local.entity.CategoryEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for category database operations.
 *
 * Provides CRUD operations for the categories table.
 * Categories are filtered by transaction type (INCOME/EXPENSE).
 */
@Dao
interface CategoryDao {

    /**
     * Inserts or updates a category.
     * Uses REPLACE strategy: updates if ID exists, inserts otherwise.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategory(category: CategoryEntity)

    /** Updates an existing category's properties. */
    @Update
    suspend fun update(category: CategoryEntity)

    /**
     * Bulk inserts categories with REPLACE strategy.
     * Used for restore operations.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(categories: List<CategoryEntity>)

    /** Permanently removes a category from the database. */
    @Delete
    suspend fun deleteCategory(category: CategoryEntity)

    /**
     * Observes categories filtered by transaction type.
     * Returns categories ordered by sortOrder (ascending), then ID (descending).
     */
    @Query("SELECT * FROM categories WHERE type = :type ORDER BY sortOrder ASC, id ASC")
    fun getCategoriesByType(type: String): Flow<List<CategoryEntity>>

    @Query("SELECT MAX(sortOrder) FROM categories WHERE type = :type")
    suspend fun getMaxSortOrder(type: String): Int?

    /** Retrieves all categories as a one-time snapshot (for backup). */
    @Query("SELECT * FROM categories")
    suspend fun getAllCategoriesOneShot(): List<CategoryEntity>

    /** Returns how many custom (non-default) categories exist. */
    @Query("SELECT COUNT(*) FROM categories WHERE isDefault = 0")
    suspend fun getCustomCategoryCount(): Int

    /** Deletes all custom (non-default) categories. */
    @Query("DELETE FROM categories WHERE isDefault = 0")
    suspend fun deleteAllCustomCategories()
}
