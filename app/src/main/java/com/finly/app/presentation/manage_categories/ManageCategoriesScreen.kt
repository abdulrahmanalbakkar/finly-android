package com.finly.app.presentation.manage_categories

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.finly.app.R
import com.finly.app.domain.model.Category
import com.finly.app.domain.model.TransactionType
import com.finly.app.common.getLocalizedCategoryName

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ManageCategoriesScreen(
    onNavigateUp: () -> Unit,
    viewModel: ManageCategoriesViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.manage_categories_title)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateUp) {
                        Icon(Icons.Default.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.TopCenter // Center content if constrained
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp) // Constrain width for landscape/tablets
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

                // 2. The List
                val categories = state.categories
                val storedDefaultId = if (state.selectedTab == TransactionType.INCOME) state.defaultIncomeCategoryId else state.defaultExpenseCategoryId
                // If no default is saved, we visually select the first one (implicit default)
                val currentDefaultId = storedDefaultId ?: categories.firstOrNull()?.id
                
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(items = categories, key = { it.id }) { category ->
                        CategoryItem(
                            category = category,
                            isDefault = category.isDefault, // This is 'system default' (protected)
                            isUserDefault = category.id == currentDefaultId, // This is 'user preferred'
                            onDelete = { viewModel.onEvent(ManageCategoriesEvent.DeleteCategory(category)) },
                            onSetDefault = { viewModel.onEvent(ManageCategoriesEvent.SetDefaultCategory(category)) }
                        )
                    }
                }

                // 3. Add New Section
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.medium)
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = state.newCategoryName,
                        onValueChange = { viewModel.onEvent(ManageCategoriesEvent.EnteredCategoryName(it)) },
                        placeholder = { Text(stringResource(R.string.new_category_hint)) },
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
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp), // Check padding consistency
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
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                }
            } else {
                Spacer(modifier = Modifier.width(48.dp)) // Maintain alignment if needed
            }
        }
    }
}