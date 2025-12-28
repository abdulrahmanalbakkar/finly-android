package com.finly.app.presentation.manage_categories

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.Icons

import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Divider
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.finly.app.R
import com.finly.app.common.clearFocusOnTap
import com.finly.app.domain.model.Category
import com.finly.app.domain.model.TransactionType
import com.finly.app.common.getLocalizedCategoryName

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ManageCategoriesScreen(
    onNavigateUp: () -> Unit,
    viewModel: ManageCategoriesViewModel = hiltViewModel()
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.manage_categories_title)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateUp) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                            modifier = Modifier.scale(if (androidx.compose.ui.platform.LocalLayoutDirection.current == androidx.compose.ui.unit.LayoutDirection.Rtl) -1f else 1f, 1f)
                        )
                    }
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            ManageCategoriesSheet(viewModel = viewModel)
        }
    }
}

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
                    colors = androidx.compose.material3.ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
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
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = state.newCategoryName,
                    onValueChange = { viewModel.onEvent(ManageCategoriesEvent.EnteredCategoryName(it)) },
                    label = { Text(stringResource(R.string.new_category_hint)) },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = { viewModel.onEvent(ManageCategoriesEvent.AddCategory) },
                    enabled = state.newCategoryName.isNotBlank()
                ) {
                    Icon(Icons.Default.Add, contentDescription = stringResource(R.string.add))
                }
            }

            val listState = rememberLazyListState()

            // Auto-scroll to top when a new category is added
            LaunchedEffect(state.categories.size) {
                if (state.categories.isNotEmpty()) {
                    listState.animateScrollToItem(0)
                }
            }

            // 3. The List
            val categories = state.categories
            val storedDefaultId =
                if (state.selectedTab == TransactionType.INCOME) state.defaultIncomeCategoryId else state.defaultExpenseCategoryId
                
            // Verify that the stored default actually exists in the current list
            val verifiedDefaultId = storedDefaultId?.takeIf { id -> categories.any { it.id == id } }
            
            // If no valid default is saved (or it points to a deleted item), we visually select the first one (implicit default)
            val currentDefaultId = verifiedDefaultId ?: categories.firstOrNull()?.id

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp) // Removed spacing, handled by padding/dividers
            ) {
                items(items = categories, key = { it.id }) { category ->
                    CategoryItem(
                        category = category,
                        isDefault = category.isDefault, // This is 'system default' (protected)
                        isUserDefault = category.id == currentDefaultId, // This is 'user preferred'
                        onDelete = {
                            viewModel.onEvent(
                                ManageCategoriesEvent.DeleteCategoryRequest(
                                    category
                                )
                            )
                        },
                        onSetDefault = {
                            viewModel.onEvent(
                                ManageCategoriesEvent.SetDefaultCategory(
                                    category
                                )
                            )
                        }
                    )
                    Divider(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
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
    isUserDefault: Boolean, // User Selected
    onDelete: () -> Unit,
    onSetDefault: () -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onSetDefault)
            .padding(vertical = 12.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Radio Button for Default Selection
        RadioButton(
            selected = isUserDefault,
            onClick = onSetDefault
        )

        Text(
            text = getLocalizedCategoryName(category.name),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f)
        )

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
            Spacer(modifier = Modifier.width(48.dp)) // Maintain alignment if needed
        }
    }
}