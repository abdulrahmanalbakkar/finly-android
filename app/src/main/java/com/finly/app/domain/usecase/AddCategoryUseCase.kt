package com.finly.app.domain.usecase

import com.finly.app.domain.model.Category
import com.finly.app.domain.repository.CategoryRepository
import javax.inject.Inject

class AddCategoryUseCase @Inject constructor(
    private val repository: CategoryRepository
) {
    suspend operator fun invoke(category: Category) {
        if (category.name.isBlank()) return // Simple validation
        repository.insertCategory(category)
    }
}