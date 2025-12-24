package com.finly.app.domain.usecase

import com.finly.app.domain.model.Category
import com.finly.app.domain.model.TransactionType
import com.finly.app.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetCategoriesUseCase @Inject constructor(
    private val repository: CategoryRepository
) {
    operator fun invoke(type: TransactionType): Flow<List<Category>> {
        return repository.getCategories(type)
    }
}