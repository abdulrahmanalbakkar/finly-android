package com.finly.app.presentation.manage_categories

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.finly.app.R
import com.finly.app.common.clearFocusOnTap
import com.finly.app.common.getLocalizedCategoryName
import com.finly.app.domain.model.Category
import com.finly.app.domain.model.TransactionType

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ManageCategoriesSheet(
    viewModel: ManageCategoriesViewModel = hiltViewModel(),
    initialType: TransactionType? = null
) {
    LaunchedEffect(initialType) {
        if (initialType != null) {
            viewModel.onEvent(ManageCategoriesEvent.ChangeTab(initialType))
        }
    }

    val state by viewModel.state.collectAsState()

    if (state.categoryToDelete != null) {
        AlertDialog(
            onDismissRequest = { viewModel.onEvent(ManageCategoriesEvent.CancelDeleteCategory) },
            title = { Text(stringResource(R.string.delete_category_title)) },
            text = {
                Text(
                    stringResource(
                        R.string.delete_category_message_with_count,
                        state.categoryDeletionTransactionCount
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.onEvent(ManageCategoriesEvent.ConfirmDeleteCategory)
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(stringResource(R.string.delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.onEvent(ManageCategoriesEvent.CancelDeleteCategory) }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    if (state.categoryToEdit != null) {
        AlertDialog(
            onDismissRequest = { viewModel.onEvent(ManageCategoriesEvent.CancelEditCategory) },
            title = { Text(stringResource(R.string.edit_category_title)) },
            text = {
                OutlinedTextField(
                    value = state.editCategoryName,
                    onValueChange = { viewModel.onEvent(ManageCategoriesEvent.EditCategoryNameChange(it)) },
                    label = { Text(stringResource(R.string.category_name)) },
                    singleLine = true,
                    isError = state.editCategoryError != null,
                    supportingText = {
                        state.editCategoryError?.let { errorId ->
                            Text(stringResource(errorId), color = MaterialTheme.colorScheme.error)
                        }
                    }
                )
            },
            confirmButton = {
                TextButton(onClick = { viewModel.onEvent(ManageCategoriesEvent.ConfirmEditCategory) }) {
                     Text(stringResource(R.string.save))
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.onEvent(ManageCategoriesEvent.CancelEditCategory) }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
    val focusManager = LocalFocusManager.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clearFocusOnTap(focusManager),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
        ) {
            // 1. Tabs (Income vs Expense)
            TabRow(selectedTabIndex = if (state.selectedTab == TransactionType.INCOME) 0 else 1) {
                Tab(
                    selected = state.selectedTab == TransactionType.INCOME,
                    onClick = { viewModel.onEvent(ManageCategoriesEvent.ChangeTab(TransactionType.INCOME)) },
                    text = { Text(stringResource(R.string.income_label)) }
                )
                Tab(
                    selected = state.selectedTab == TransactionType.EXPENSE,
                    onClick = { viewModel.onEvent(ManageCategoriesEvent.ChangeTab(TransactionType.EXPENSE)) },
                    text = { Text(stringResource(R.string.expense_label)) }
                )
            }

            // 2. Add New Section (Moved to Top)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = state.newCategoryName,
                    onValueChange = { viewModel.onEvent(ManageCategoriesEvent.EnteredCategoryName(it)) },
                    label = { Text(stringResource(R.string.new_category_hint)) },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    isError = state.categoryNameError != null,
                    supportingText = {
                        state.categoryNameError?.let { errorId ->
                            Text(stringResource(errorId), color = MaterialTheme.colorScheme.error)
                        }
                    },
                    trailingIcon = {
                        IconButton(
                            onClick = { viewModel.onEvent(ManageCategoriesEvent.AddCategory) },
                            enabled = state.newCategoryName.isNotBlank()
                        ) {
                            Icon(Icons.Default.Add, contentDescription = stringResource(R.string.add))
                        }
                    }
                )
            }

            val listState = rememberLazyListState()

            // Auto-scroll to top when a new category is added
            LaunchedEffect(state.categories.size) {
                if (state.categories.isNotEmpty()) {
                    listState.animateScrollToItem(0)
                }
            }

            // 3. The List
            val defaultCategories = state.categories.filter { it.isDefault }
            val customCategories = state.categories.filter { !it.isDefault }

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                // Custom Categories Section (First)
                if (customCategories.isNotEmpty()) {
                    item {
                        Text(
                            text = stringResource(R.string.category_header_custom),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                    items(items = customCategories.reversed(), key = { it.id }) { category ->
                        CategoryItem(
                            category = category,
                            isDefault = category.isDefault,
                            onEdit = {
                                viewModel.onEvent(ManageCategoriesEvent.EditCategoryRequest(category))
                            },
                            onDelete = {
                                viewModel.onEvent(
                                    ManageCategoriesEvent.DeleteCategoryRequest(
                                        category
                                    )
                                )
                            },
                        )
                        Divider(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    }
                }

                // Default Categories Section (Second)
                if (defaultCategories.isNotEmpty()) {
                    // Only show header if we have custom categories to distinguish from (globally)
                    if (state.hasGlobalCustomCategories) {
                        item {
                            val topPadding = if (customCategories.isNotEmpty()) 24.dp else 8.dp
                            Text(
                                text = stringResource(R.string.category_header_default),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(top = topPadding, bottom = 8.dp)
                            )
                        }
                    }
                    items(items = defaultCategories.reversed(), key = { it.id }) { category ->
                        CategoryItem(
                            category = category,
                            isDefault = category.isDefault,
                            onEdit = {
                                viewModel.onEvent(ManageCategoriesEvent.EditCategoryRequest(category))
                            },
                            onDelete = {
                                viewModel.onEvent(
                                    ManageCategoriesEvent.DeleteCategoryRequest(
                                        category
                                    )
                                )
                            },
                        )
                        Divider(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryItem(
    category: Category,
    modifier: Modifier = Modifier,
    isDefault: Boolean, // System Protected
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {


        Text(
            text = getLocalizedCategoryName(category.name),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f)
        )

        // Edit Icon
        if (!isDefault) {
             IconButton(onClick = onEdit) {
                Icon(
                    Icons.Default.Edit,
                    contentDescription = stringResource(R.string.edit_currencies), // Reusing 'Edit'
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        } else {
            Spacer(modifier = Modifier.size(48.dp)) // Maintain alignment
        }

        // Delete Icon
        if (!isDefault) {
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = stringResource(R.string.delete),
                    tint = MaterialTheme.colorScheme.error
                )
            }
        } else {
            Spacer(modifier = Modifier.size(48.dp)) // Placeholder for delete
        }
    }
}
