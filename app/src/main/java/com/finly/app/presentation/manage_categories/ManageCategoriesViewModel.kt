package com.finly.app.presentation.manage_categories

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finly.app.R
import com.finly.app.domain.model.Category
import com.finly.app.domain.model.TransactionType
import com.finly.app.domain.repository.CategoryRepository
import com.finly.app.domain.repository.UserPreferencesRepository
import com.finly.app.domain.usecase.AddCategoryUseCase
import com.finly.app.domain.usecase.DeleteCategoryUseCase
import com.finly.app.domain.usecase.EditCategoryUseCase
import com.finly.app.domain.usecase.GetCategoriesUseCase
import com.finly.app.domain.usecase.GetCategoryUsageCountUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for the Manage Categories sheet.
 *
 * Handles category CRUD operations including adding custom categories,
 * deleting user categories, and switching between Income/Expense tabs.
 *
 * Key responsibilities:
 * - Display categories filtered by transaction type
 * - Add new custom categories with validation
 * - Delete categories with usage check and confirmation
 * - Prevent deletion of system default categories
 *
 * @property getCategoriesUseCase Observes categories by type.
 * @property addCategoryUseCase Creates new categories.
 * @property deleteCategoryUseCase Removes categories.
 * @property getCategoryUsageCountUseCase Checks if category is in use.
 * @property categoryRepository Direct access for batch operations.
 * @property userPreferencesRepository Manages default category settings.
 * @property savedStateHandle Preserves state across process death.
 */
@HiltViewModel
class ManageCategoriesViewModel @Inject constructor(
    private val getCategoriesUseCase: GetCategoriesUseCase,
    private val addCategoryUseCase: AddCategoryUseCase,
    private val editCategoryUseCase: EditCategoryUseCase,
    private val deleteCategoryUseCase: DeleteCategoryUseCase,
    private val getCategoryUsageCountUseCase: GetCategoryUsageCountUseCase,
    private val categoryRepository: CategoryRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _state = MutableStateFlow(
        ManageCategoriesState(
            selectedTab = savedStateHandle.get<String>("tab")?.let {
                try { TransactionType.valueOf(it) } catch (e: Exception) { TransactionType.EXPENSE }
            } ?: TransactionType.EXPENSE
        )
    )
    val state = _state.asStateFlow()

    private var loadCategoriesJob: Job? = null

    init {
        loadCategories()
        observeDefaultCategories()
        observeGlobalCustomCategories()
    }

    /** Observes user preferences to track default category IDs. */
    private fun observeDefaultCategories() {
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

    /** Observes ALL categories to check if ANY custom category exists globally. */
    private fun observeGlobalCustomCategories() {
        kotlinx.coroutines.flow.combine(
            getCategoriesUseCase(TransactionType.INCOME),
            getCategoriesUseCase(TransactionType.EXPENSE)
        ) { income, expense ->
            income.any { !it.isDefault } || expense.any { !it.isDefault }
        }.onEach { hasCustom ->
            _state.update { it.copy(hasGlobalCustomCategories = hasCustom) }
        }.launchIn(viewModelScope)
    }

    /**
     * Handles UI events from the Manage Categories sheet.
     */
    fun onEvent(event: ManageCategoriesEvent) {
        when (event) {
            is ManageCategoriesEvent.ChangeTab -> {
                _state.update { 
                    it.copy(
                        selectedTab = event.type,
                        newCategoryName = "",
                        categoryNameError = null
                    ) 
                }
                loadCategories()
            }

            is ManageCategoriesEvent.EnteredCategoryName -> {
                _state.update { it.copy(newCategoryName = event.name, categoryNameError = null) }
            }

            is ManageCategoriesEvent.AddCategory -> addNewCategory()

            is ManageCategoriesEvent.DeleteCategoryRequest -> requestCategoryDeletion(event.category)

            is ManageCategoriesEvent.ConfirmDeleteCategory -> confirmCategoryDeletion()

            is ManageCategoriesEvent.CancelDeleteCategory -> {
                _state.update { 
                    it.copy(categoryToDelete = null, categoryDeletionTransactionCount = 0) 
                }
            }

            is ManageCategoriesEvent.EditCategoryRequest -> {
                _state.update { 
                    it.copy(
                        categoryToEdit = event.category,
                        editCategoryName = event.category.name,
                        editCategoryError = null
                    ) 
                }
            }

            is ManageCategoriesEvent.EditCategoryNameChange -> {
                _state.update { it.copy(editCategoryName = event.name, editCategoryError = null) }
            }

            is ManageCategoriesEvent.ConfirmEditCategory -> confirmCategoryEdit()

            is ManageCategoriesEvent.CancelEditCategory -> {
                _state.update { it.copy(categoryToEdit = null, editCategoryName = "", editCategoryError = null) }
            }
        }
    }

    /** Validates and adds a new category. */
    private fun addNewCategory() {
        val name = _state.value.newCategoryName.trim()
        if (name.isBlank()) return 
        
        val exists = _state.value.categories.any { it.name.equals(name, ignoreCase = true) }
        if (exists) {
            _state.update { it.copy(categoryNameError = R.string.error_category_exists) }
            return 
        }

        viewModelScope.launch {
            val newCategory = Category(
                name = name,
                type = _state.value.selectedTab
            )
            addCategoryUseCase(newCategory)
            _state.update { it.copy(newCategoryName = "") }
        }
    }

    /**
     * Initiates category deletion with usage check.
     * Shows confirmation dialog if category has transactions.
     */
    private fun requestCategoryDeletion(category: Category) {
        viewModelScope.launch {
            val count = getCategoryUsageCountUseCase(category.name, category.type)
            if (count > 0) {
                _state.update { 
                    it.copy(categoryToDelete = category, categoryDeletionTransactionCount = count) 
                }
            } else {
                deleteCategoryUseCase(category)
            }
        }
    }

    /** Confirms and executes pending category deletion. */
    private fun confirmCategoryDeletion() {
        viewModelScope.launch {
            _state.value.categoryToDelete?.let { category ->
                deleteCategoryUseCase(category)
                _state.update { 
                    it.copy(categoryToDelete = null, categoryDeletionTransactionCount = 0) 
                }
            }
        }
    }

    /** Validates and executes category renaming. */
    private fun confirmCategoryEdit() {
        val category = _state.value.categoryToEdit ?: return
        val newName = _state.value.editCategoryName.trim()
        
        if (newName.isBlank()) return

        // Check for duplicates (excluding itself)
        val exists = _state.value.categories.any { 
            it.id != category.id && it.name.equals(newName, ignoreCase = true) 
        }
        
        if (exists) {
            _state.update { it.copy(editCategoryError = R.string.error_category_exists) }
            return
        }

        viewModelScope.launch {
            editCategoryUseCase(category, newName)
            _state.update { 
                it.copy(
                    categoryToEdit = null, 
                    editCategoryName = "", 
                    editCategoryError = null 
                ) 
            }
        }
    }

    /** Loads categories for the currently selected tab. */
    private fun loadCategories() {
        loadCategoriesJob?.cancel()
        loadCategoriesJob = getCategoriesUseCase(_state.value.selectedTab)
            .onEach { list -> _state.update { it.copy(categories = list) } }
            .launchIn(viewModelScope)
    }
}


/**
 * UI state for the Manage Categories sheet.
 *
 * @property selectedTab Current Income/Expense tab.
 * @property categories List of categories for the selected tab.
 * @property newCategoryName Text input for new category name.
 * @property defaultIncomeCategoryId ID of the default income category.
 * @property defaultExpenseCategoryId ID of the default expense category.
 * @property categoryToDelete Category pending deletion confirmation.
 * @property categoryDeletionTransactionCount Transactions using category to delete.
 * @property categoryNameError Validation error resource ID, or null.
 */
data class ManageCategoriesState(
    val selectedTab: TransactionType = TransactionType.EXPENSE,
    val categories: List<Category> = emptyList(),
    val newCategoryName: String = "",
    val defaultIncomeCategoryId: Int? = null,
    val defaultExpenseCategoryId: Int? = null,
    val categoryToDelete: Category? = null,
    val categoryDeletionTransactionCount: Int = 0,
    val categoryNameError: Int? = null,
    val categoryToEdit: Category? = null,
    val editCategoryName: String = "",
    val editCategoryError: Int? = null,
    val hasGlobalCustomCategories: Boolean = false
)

/**
 * Events that can occur in the Manage Categories sheet.
 */
sealed class ManageCategoriesEvent {
    /** User switched between Income/Expense tabs. */
    data class ChangeTab(val type: TransactionType) : ManageCategoriesEvent()
    
    /** User typed in the new category input field. */
    data class EnteredCategoryName(val name: String) : ManageCategoriesEvent()
    
    /** User requested to add the new category. */
    data object AddCategory : ManageCategoriesEvent()
    
    /** User requested to delete a category. */
    data class DeleteCategoryRequest(val category: Category) : ManageCategoriesEvent()
    
    /** User confirmed category deletion in dialog. */
    data object ConfirmDeleteCategory : ManageCategoriesEvent()
    
    /** User cancelled category deletion dialog. */
    /** User cancelled category deletion dialog. */
    data object CancelDeleteCategory : ManageCategoriesEvent()

    /** User requested to edit a category. */
    data class EditCategoryRequest(val category: Category) : ManageCategoriesEvent()

    /** User typed in the edit category input field. */
    data class EditCategoryNameChange(val name: String) : ManageCategoriesEvent()

    /** User confirmed category edit. */
    data object ConfirmEditCategory : ManageCategoriesEvent()

    /** User cancelled category edit. */
    data object CancelEditCategory : ManageCategoriesEvent()
}