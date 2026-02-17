package com.finly.app.data.repository

import com.finly.app.data.local.dao.CategoryDao
import com.finly.app.data.local.entity.toDomain
import com.finly.app.data.local.entity.toEntity
import com.finly.app.domain.model.Category
import com.finly.app.domain.model.TransactionType
import com.finly.app.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class CategoryRepositoryImpl @Inject constructor(
    private val dao: CategoryDao
) : CategoryRepository {

    override fun getCategories(type: TransactionType): Flow<List<Category>> {
        return dao.getCategoriesByType(type.name).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun insertCategory(category: Category) {
        dao.insertCategory(category.toEntity())
    }

    override suspend fun updateCategory(category: Category) {
        dao.update(category.toEntity())
    }

    override suspend fun deleteCategory(category: Category) {
        dao.deleteCategory(category.toEntity())
    }

    override suspend fun getAllCategoriesOneShot(): List<Category> {
        return dao.getAllCategoriesOneShot().map { it.toDomain() }
    }

    override suspend fun getCustomCategoryCount(): Int {
        return dao.getCustomCategoryCount()
    }

    override suspend fun insertAll(categories: List<Category>) {
        dao.insertAll(categories.map { it.toEntity() })
    }

    override suspend fun getMaxSortOrder(type: TransactionType): Int? {
        return dao.getMaxSortOrder(type.name)
    }

    override suspend fun deleteAllCustomCategories() {
        dao.deleteAllCustomCategories()
    }
}
