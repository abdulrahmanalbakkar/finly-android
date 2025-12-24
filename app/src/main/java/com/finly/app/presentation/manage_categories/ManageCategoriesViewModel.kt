package com.finly.app.presentation.manage_categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finly.app.domain.model.Category
import com.finly.app.domain.model.TransactionType
import com.finly.app.domain.usecase.AddCategoryUseCase
import com.finly.app.domain.usecase.DeleteCategoryUseCase
import com.finly.app.domain.usecase.GetCategoriesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ManageCategoriesViewModel @Inject constructor(
    private val getCategoriesUseCase: GetCategoriesUseCase,
    private val addCategoryUseCase: AddCategoryUseCase,
    private val deleteCategoryUseCase: DeleteCategoryUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(ManageCategoriesState())
    val state = _state.asStateFlow()

    init {
        loadCategories()
    }

    fun onEvent(event: ManageCategoriesEvent) {
        when (event) {
            is ManageCategoriesEvent.ChangeTab -> {
                _state.update { it.copy(selectedTab = event.type) }
                loadCategories()
            }
            is ManageCategoriesEvent.EnteredCategoryName -> {
                _state.update { it.copy(newCategoryName = event.name) }
            }
            is ManageCategoriesEvent.AddCategory -> {
                viewModelScope.launch {
                    val newCategory = Category(
                        name = _state.value.newCategoryName,
                        type = _state.value.selectedTab
                    )
                    addCategoryUseCase(newCategory)
                    _state.update { it.copy(newCategoryName = "") } // Clear input
                }
            }
            is ManageCategoriesEvent.DeleteCategory -> {
                viewModelScope.launch {
                    deleteCategoryUseCase(event.category)
                }
            }
        }
    }

    private fun loadCategories() {
        getCategoriesUseCase(_state.value.selectedTab).onEach { list ->
            _state.update { it.copy(categories = list) }
        }.launchIn(viewModelScope)
    }
}

data class ManageCategoriesState(
    val selectedTab: TransactionType = TransactionType.EXPENSE,
    val categories: List<Category> = emptyList(),
    val newCategoryName: String = ""
)

sealed class ManageCategoriesEvent {
    data class ChangeTab(val type: TransactionType) : ManageCategoriesEvent()
    data class EnteredCategoryName(val name: String) : ManageCategoriesEvent()
    data object AddCategory : ManageCategoriesEvent()
    data class DeleteCategory(val category: Category) : ManageCategoriesEvent()
}