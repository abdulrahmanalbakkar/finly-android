package com.finly.app.presentation.home.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune // Filter icon
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.finly.app.domain.model.TransactionType
import com.finly.app.presentation.home.TransactionFilterState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchAndFilterBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onFilterClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = { Text(stringResource(com.finly.app.R.string.search_transactions_hint)) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        trailingIcon = {
            IconButton(onClick = onFilterClick) {
                Icon(Icons.Default.Tune, contentDescription = stringResource(com.finly.app.R.string.filter_transactions_title))
            }
        },
        singleLine = true,
        shape = MaterialTheme.shapes.medium,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveFilterChips(
    filterState: TransactionFilterState,
    onRemoveType: (TransactionType) -> Unit,
    onRemoveCategory: (String) -> Unit,
    onClearDate: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Type Chips
        items(filterState.types.toList()) { type ->
            InputChip(
                selected = true,
                onClick = { onRemoveType(type) },
                label = { Text(getLocalizedTransactionType(type)) },
                trailingIcon = { Icon(Icons.Default.Close, null, Modifier.size(16.dp)) }
            )
        }

        // Date Chip
        if (filterState.dateRange.first != null || filterState.dateRange.second != null) {
            item {
                InputChip(
                    selected = true,
                    onClick = { onClearDate() },
                    label = { Text(stringResource(com.finly.app.R.string.filter_date_range)) },
                    leadingIcon = { Icon(Icons.Default.DateRange, null, Modifier.size(16.dp)) },
                    trailingIcon = { Icon(Icons.Default.Close, null, Modifier.size(16.dp)) }
                )
            }
        }

        // Category Chips
        items(filterState.categories.toList()) { cat ->
            InputChip(
                selected = true,
                onClick = { onRemoveCategory(cat) },
                label = { Text(com.finly.app.common.getLocalizedCategoryName(cat)) },
                trailingIcon = { Icon(Icons.Default.Close, null, Modifier.size(16.dp)) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FilterBottomSheet(
    currentFilter: TransactionFilterState,
    allCategories: List<String>,
    onApply: (TransactionFilterState) -> Unit,
    onDismiss: () -> Unit
) {
    // Local state for the sheet manipulation before applying
    var tempFilter by remember { mutableStateOf(currentFilter) }

    // Date Picker State logic would go here (simplified for brevity)
    // You can use DatePickerDialog from Android context or Material3 DatePicker

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .padding(bottom = 16.dp), // Extra padding for nav bar
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(stringResource(com.finly.app.R.string.filter_transactions_title), style = MaterialTheme.typography.titleLarge)
        Divider()

        // 1. Type Filter
        Text(stringResource(com.finly.app.R.string.filter_type), style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TransactionType.values().forEach { type ->
                FilterChip(
                    selected = tempFilter.types.contains(type),
                    onClick = {
                        val newTypes = if (tempFilter.types.contains(type))
                            tempFilter.types - type
                        else
                            tempFilter.types + type
                        tempFilter = tempFilter.copy(types = newTypes)
                    },
                    label = { Text(getLocalizedTransactionType(type)) }
                )
            }
        }

        // 2. Categories
        Text(stringResource(com.finly.app.R.string.filter_categories), style = MaterialTheme.typography.titleMedium)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            allCategories.forEach { category ->
                FilterChip(
                    selected = tempFilter.categories.contains(category),
                    onClick = {
                        val newCats = if (tempFilter.categories.contains(category))
                            tempFilter.categories - category
                        else
                            tempFilter.categories + category
                        tempFilter = tempFilter.copy(categories = newCats)
                    },
                    label = { Text(com.finly.app.common.getLocalizedCategoryName(category)) }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Actions
        Row(modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = {
                    onApply(TransactionFilterState()) // Clear All
                    onDismiss()
                },
                modifier = Modifier.weight(1f)
            ) {
                Text(stringResource(com.finly.app.R.string.clear_all))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Button(
                onClick = {
                    onApply(tempFilter)
                    onDismiss()
                },
                modifier = Modifier.weight(1f)
            ) {
                Text(stringResource(com.finly.app.R.string.apply_results))
            }
        }
    }
}

@Composable
fun getLocalizedTransactionType(type: TransactionType): String {
    return when (type) {
        TransactionType.INCOME -> androidx.compose.ui.res.stringResource(com.finly.app.R.string.income_label)
        TransactionType.EXPENSE -> androidx.compose.ui.res.stringResource(com.finly.app.R.string.expense_label)
    }
}