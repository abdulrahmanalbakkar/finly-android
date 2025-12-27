package com.finly.app.presentation.manage_categories

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.finly.app.R
import com.finly.app.domain.model.Category
import com.finly.app.domain.model.TransactionType
import com.finly.app.common.getLocalizedCategoryName

@OptIn(ExperimentalMaterial3Api::class)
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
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
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp)
            ) {
                items(state.categories) { category ->
                    CategoryItem(
                        category = category,
                        onDelete = { viewModel.onEvent(ManageCategoriesEvent.DeleteCategory(category)) }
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

@Composable
fun CategoryItem(category: Category, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = getLocalizedCategoryName(category.name), style = MaterialTheme.typography.bodyLarge)
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Gray)
            }
        }
    }
}