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
import java.util.Collections
import com.finly.app.domain.repository.UserPreferencesRepository

@HiltViewModel
class ManageCategoriesViewModel @Inject constructor(
    private val getCategoriesUseCase: GetCategoriesUseCase,
    private val addCategoryUseCase: AddCategoryUseCase,
    private val deleteCategoryUseCase: DeleteCategoryUseCase,
    private val getCategoryUsageCountUseCase: com.finly.app.domain.usecase.GetCategoryUsageCountUseCase,
    private val categoryRepository: com.finly.app.domain.repository.CategoryRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val savedStateHandle: androidx.lifecycle.SavedStateHandle
) : ViewModel() {

    private val _state = MutableStateFlow(
        ManageCategoriesState(
            selectedTab = savedStateHandle.get<String>("tab")?.let {
                try {
                    TransactionType.valueOf(it)
                } catch (e: Exception) {
                    TransactionType.EXPENSE
                }
            } ?: TransactionType.EXPENSE
        )
    )
    val state = _state.asStateFlow()

    private var loadCategoriesJob: kotlinx.coroutines.Job? = null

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

            is ManageCategoriesEvent.DeleteCategoryRequest -> {
                viewModelScope.launch {
                    val count = getCategoryUsageCountUseCase(event.category.name, event.category.type)
                    if (count > 0) {
                        // Show dialog
                        _state.update { 
                            it.copy(
                                categoryToDelete = event.category,
                                categoryDeletionTransactionCount = count
                            ) 
                        }
                    } else {
                        // Delete immediately
                        deleteCategoryUseCase(event.category)
                    }
                }
            }

            is ManageCategoriesEvent.ConfirmDeleteCategory -> {
                viewModelScope.launch {
                    _state.value.categoryToDelete?.let { category ->
                        deleteCategoryUseCase(category)
                        _state.update { 
                            it.copy(
                                categoryToDelete = null,
                                categoryDeletionTransactionCount = 0
                            ) 
                        }
                    }
                }
            }

            is ManageCategoriesEvent.CancelDeleteCategory -> {
                _state.update { 
                    it.copy(
                        categoryToDelete = null,
                        categoryDeletionTransactionCount = 0
                    ) 
                }
            }

            is ManageCategoriesEvent.SetDefaultCategory -> {
                viewModelScope.launch {
                    userPreferencesRepository.setDefaultCategory(
                        event.category.type,
                        event.category.id
                    )
                }
            }
        }
    }

    private fun loadCategories() {
        loadCategoriesJob?.cancel()
        loadCategoriesJob = getCategoriesUseCase(_state.value.selectedTab)
            .onEach { list ->
                _state.update { it.copy(categories = list) }
            }
            .launchIn(viewModelScope)
    }

    private fun performDelete(category: Category) {
        viewModelScope.launch {
            // Check if we are deleting the default category
            val isDefault = when (category.type) {
                TransactionType.INCOME -> _state.value.defaultIncomeCategoryId == category.id
                TransactionType.EXPENSE -> _state.value.defaultExpenseCategoryId == category.id
            }

            if (isDefault) {
                // Find a replacement default: Revert to System Default (Food/Salary)
                val currentList = _state.value.categories
                
                // Find the system default category for this type
                val systemDefault = currentList.find { it.isDefault }
                
                // Fallback to adjacent if for some reason system default is missing (shouldn't happen)
                val fallback = systemDefault ?: run {
                    val index = currentList.indexOfFirst { it.id == category.id }
                    if (index != -1) currentList.getOrNull(index + 1) ?: currentList.getOrNull(index - 1) else null
                }
                    
                if (fallback != null) {
                    userPreferencesRepository.setDefaultCategory(category.type, fallback.id)
                    // Small delay to ensure pref update propagates before delete triggers list refresh
                    kotlinx.coroutines.delay(100) 
                }
            }

            deleteCategoryUseCase(category)
        }
    }

    init {
        loadCategories()
        viewModelScope.launch {
            userPreferencesRepository.getUserPreferences().collect { prefs ->
                _state.update {
                    it.copy(
                        defaultIncomeCategoryId = prefs.defaultIncomeCategoryId,
                        defaultExpenseCategoryId = prefs.defaultExpenseCategoryId
                    )
                }
            }
        }
    }
}

data class ManageCategoriesState(
    val selectedTab: TransactionType = TransactionType.EXPENSE,
    val categories: List<Category> = emptyList(),
    val newCategoryName: String = "",
    val defaultIncomeCategoryId: Int? = null,
    val defaultExpenseCategoryId: Int? = null,
    val categoryToDelete: Category? = null,
    val categoryDeletionTransactionCount: Int = 0
)

sealed class ManageCategoriesEvent {
    data class ChangeTab(val type: TransactionType) : ManageCategoriesEvent()
    data class EnteredCategoryName(val name: String) : ManageCategoriesEvent()
    data object AddCategory : ManageCategoriesEvent()
    data class DeleteCategoryRequest(val category: Category) : ManageCategoriesEvent()
    data object ConfirmDeleteCategory : ManageCategoriesEvent()
    data object CancelDeleteCategory : ManageCategoriesEvent()
    data class SetDefaultCategory(val category: Category) : ManageCategoriesEvent()
}