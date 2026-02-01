package com.finly.app.presentation.home.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.rememberNestedScrollInteropConnection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.finly.app.R
import com.finly.app.common.getLocalizedCategoryName
import com.finly.app.domain.model.Category
import com.finly.app.domain.model.TransactionType
import com.finly.app.presentation.home.TransactionFilterState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FilterBottomSheet(
    currentFilter: TransactionFilterState,
    allCategories: List<Category>,
    onGetFilteredCount: (TransactionFilterState) -> Int,
    onApply: (TransactionFilterState) -> Unit,
    onDismiss: () -> Unit
) {
    var tempFilter by remember { mutableStateOf(currentFilter) }
    var categorySearch by remember { mutableStateOf("") }
    
    // Separate text state for amount fields to handle decimals properly
    // Format without trailing .0 for whole numbers
    var minAmountText by remember {
        mutableStateOf(currentFilter.amountRange.first?.let { formatAmount(it) } ?: "")
    }
    var maxAmountText by remember {
        mutableStateOf(currentFilter.amountRange.second?.let { formatAmount(it) } ?: "")
    }

    val focusManager = LocalFocusManager.current

    // Calculate live result count
    val filteredCount by remember(tempFilter) {
        derivedStateOf { onGetFilteredCount(tempFilter) }
    }

    // Separate categories by type and reverse order
    val incomeCategories = remember(allCategories) {
        allCategories.filter { it.type == TransactionType.INCOME }.reversed()
    }
    val expenseCategories = remember(allCategories) {
        allCategories.filter { it.type == TransactionType.EXPENSE }.reversed()
    }

    // Filter categories by search
    val filteredIncomeCategories by remember(incomeCategories, categorySearch) {
        derivedStateOf {
            if (categorySearch.isBlank()) incomeCategories
            else incomeCategories.filter { it.name.contains(categorySearch, ignoreCase = true) }
        }
    }
    val filteredExpenseCategories by remember(expenseCategories, categorySearch) {
        derivedStateOf {
            if (categorySearch.isBlank()) expenseCategories
            else expenseCategories.filter { it.name.contains(categorySearch, ignoreCase = true) }
        }
    }

    // Check if any filter is active for reset button visibility
    val hasAnyFilter = tempFilter.types.isNotEmpty() ||
            tempFilter.categories.isNotEmpty() ||
            tempFilter.amountRange.first != null ||
            tempFilter.amountRange.second != null

    // Check if min > max for validation
    val isAmountRangeInvalid = tempFilter.amountRange.let { (min, max) ->
        min != null && max != null && min > max
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { focusManager.clearFocus() }
            .padding(bottom = 8.dp)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = stringResource(R.string.filter_transactions_title),
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = stringResource(R.string.filter_showing_results, filteredCount),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            // Reset button - always visible to prevent layout shift, but only enabled when filters active
            TextButton(
                onClick = {
                    tempFilter = TransactionFilterState()
                    categorySearch = ""
                    minAmountText = ""
                    maxAmountText = ""
                },
                enabled = hasAnyFilter,
                modifier = Modifier.alpha(if (hasAnyFilter) 1f else 0f)
            ) {
                Text(stringResource(R.string.filter_reset))
            }
        }

        HorizontalDivider()

        // Scrollable content with nestedScroll to work properly with bottom sheet
        Column(
            modifier = Modifier
                .weight(1f, fill = false)
                .nestedScroll(rememberNestedScrollInteropConnection())
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(top = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Amount Range Section
            FilterSection(title = stringResource(R.string.filter_amount_range)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = minAmountText,
                        onValueChange = { value ->
                            // Allow digits and at most one decimal point with max 2 decimal places
                            if (value.isEmpty() || value.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
                                minAmountText = value
                                tempFilter = tempFilter.copy(
                                    amountRange = value.toDoubleOrNull() to tempFilter.amountRange.second
                                )
                            }
                        },
                        placeholder = { Text(stringResource(R.string.filter_amount_min)) },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal,
                            imeAction = ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        isError = isAmountRangeInvalid
                    )
                    Text("–", style = MaterialTheme.typography.bodyLarge)
                    OutlinedTextField(
                        value = maxAmountText,
                        onValueChange = { value ->
                            // Allow digits and at most one decimal point with max 2 decimal places
                            if (value.isEmpty() || value.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
                                maxAmountText = value
                                tempFilter = tempFilter.copy(
                                    amountRange = tempFilter.amountRange.first to value.toDoubleOrNull()
                                )
                            }
                        },
                        placeholder = { Text(stringResource(R.string.filter_amount_max)) },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        isError = isAmountRangeInvalid
                    )
                }
            }

            // Transaction Type Section
            FilterSection(title = stringResource(R.string.filter_type)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    TransactionType.entries.forEach { type ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = tempFilter.types.contains(type),
                                onCheckedChange = { checked ->
                                    val newTypes = if (checked)
                                        tempFilter.types + type
                                    else
                                        tempFilter.types - type
                                    tempFilter = tempFilter.copy(types = newTypes)
                                }
                            )
                            Text(
                                text = getLocalizedTransactionType(type),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }

            // Categories Section
            FilterSection(title = stringResource(R.string.filter_categories)) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Category search - only show if there are many categories
                    if (allCategories.size > 8) {
                        OutlinedTextField(
                            value = categorySearch,
                            onValueChange = { categorySearch = it },
                            placeholder = { Text(stringResource(R.string.filter_search_categories)) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                            },
                            trailingIcon = if (categorySearch.isNotEmpty()) {
                                {
                                    IconButton(onClick = { categorySearch = "" }) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = stringResource(R.string.clear_search),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            } else null,
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() })
                        )
                    }

                    // Income Categories
                    if (filteredIncomeCategories.isNotEmpty()) {
                        CategorySection(
                            title = stringResource(R.string.filter_income_categories),
                            categories = filteredIncomeCategories,
                            selectedCategories = tempFilter.categories,
                            onCategoryToggle = { categoryName ->
                                val newCats = if (tempFilter.categories.contains(categoryName))
                                    tempFilter.categories - categoryName
                                else
                                    tempFilter.categories + categoryName
                                tempFilter = tempFilter.copy(categories = newCats)
                            },
                            onSelectAll = {
                                val allNames = filteredIncomeCategories.map { it.name }.toSet()
                                tempFilter = tempFilter.copy(categories = tempFilter.categories + allNames)
                            },
                            onDeselectAll = {
                                val allNames = filteredIncomeCategories.map { it.name }.toSet()
                                tempFilter = tempFilter.copy(categories = tempFilter.categories - allNames)
                            }
                        )
                    }

                    // Expense Categories
                    if (filteredExpenseCategories.isNotEmpty()) {
                        CategorySection(
                            title = stringResource(R.string.filter_expense_categories),
                            categories = filteredExpenseCategories,
                            selectedCategories = tempFilter.categories,
                            onCategoryToggle = { categoryName ->
                                val newCats = if (tempFilter.categories.contains(categoryName))
                                    tempFilter.categories - categoryName
                                else
                                    tempFilter.categories + categoryName
                                tempFilter = tempFilter.copy(categories = newCats)
                            },
                            onSelectAll = {
                                val allNames = filteredExpenseCategories.map { it.name }.toSet()
                                tempFilter = tempFilter.copy(categories = tempFilter.categories + allNames)
                            },
                            onDeselectAll = {
                                val allNames = filteredExpenseCategories.map { it.name }.toSet()
                                tempFilter = tempFilter.copy(categories = tempFilter.categories - allNames)
                            }
                        )
                    }

                    // No categories match message
                    if (filteredIncomeCategories.isEmpty() && filteredExpenseCategories.isEmpty() && categorySearch.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.filter_no_categories_match),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
        }

        // Apply Button
        Button(
            onClick = {
                onApply(tempFilter)
                onDismiss()
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 8.dp),
            enabled = !isAmountRangeInvalid
        ) {
            Text(stringResource(R.string.filter_apply))
        }
    }
}

/**
 * A styled section container for filter groups - matches settings screen card style.
 */
@Composable
private fun FilterSection(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            content()
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun CategorySection(
    title: String,
    categories: List<Category>,
    selectedCategories: Set<String>,
    onCategoryToggle: (String) -> Unit,
    onSelectAll: () -> Unit,
    onDeselectAll: () -> Unit
) {
    val allSelected = categories.all { it.name in selectedCategories }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            TextButton(onClick = if (allSelected) onDeselectAll else onSelectAll) {
                Text(
                    text = if (allSelected)
                        stringResource(R.string.filter_deselect_all)
                    else
                        stringResource(R.string.filter_select_all),
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            categories.forEach { category ->
                FilterChip(
                    selected = selectedCategories.contains(category.name),
                    onClick = { onCategoryToggle(category.name) },
                    label = { Text(getLocalizedCategoryName(category.name)) }
                )
            }
        }
    }
}

/**
 * Format amount without trailing .0 for whole numbers.
 */
private fun formatAmount(value: Double): String {
    return if (value == value.toLong().toDouble()) {
        value.toLong().toString()
    } else {
        value.toString()
    }
}
