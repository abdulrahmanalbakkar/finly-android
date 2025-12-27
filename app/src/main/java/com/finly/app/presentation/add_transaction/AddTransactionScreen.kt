package com.finly.app.presentation.add_transaction

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.finly.app.R
import com.finly.app.domain.model.TransactionType
import com.finly.app.common.getLocalizedCategoryName
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionScreen(
    onNavigateUp: () -> Unit,
    onNavigateToCategoryManagement: (TransactionType) -> Unit,
    viewModel: AddTransactionViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(key1 = true) {
        viewModel.eventFlow.collectLatest { event ->
            when (event) {
                is AddTransactionViewModel.UiEvent.SaveTransaction -> onNavigateUp()
                is AddTransactionViewModel.UiEvent.ShowSnackbar -> snackbarHostState.showSnackbar(event.message)
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(if (state.isEditing) stringResource(R.string.edit_transaction_title) else stringResource(R.string.add_transaction_title)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateUp) {
                        Icon(Icons.Default.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
                actions = {
                    if (state.isEditing) {
                        IconButton(onClick = { viewModel.onEvent(AddTransactionEvent.DeleteTransaction) }) {
                            Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.delete), tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            val isLandscape = maxWidth >= 600.dp
            
            if (isLandscape) {
                // Landscape: Two Columns
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Left Column (Details)
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        OutlinedTextField(
                            value = state.title,
                            onValueChange = { viewModel.onEvent(AddTransactionEvent.EnteredTitle(it)) },
                            label = { Text(stringResource(R.string.title_hint)) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        // Amount + Currency Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = state.amount,
                                onValueChange = { viewModel.onEvent(AddTransactionEvent.EnteredAmount(it)) },
                                label = { Text(stringResource(R.string.amount_hint)) },
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true
                            )
                            
                            // Currency Dropdown
                            CurrencyDropdown(
                                selectedCurrencyCode = state.selectedCurrencyCode,
                                availableCurrencies = state.availableCurrencies,
                                onCurrencySelected = { viewModel.onEvent(AddTransactionEvent.SelectCurrency(it)) }
                            )
                        }
                    }
                    
                    // Right Column (Category & Action)
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = state.type == TransactionType.INCOME,
                                    onClick = { viewModel.onEvent(AddTransactionEvent.ChangeType(TransactionType.INCOME)) }
                                )
                                Text(stringResource(R.string.income_label))
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = state.type == TransactionType.EXPENSE,
                                    onClick = { viewModel.onEvent(AddTransactionEvent.ChangeType(TransactionType.EXPENSE)) }
                                )
                                Text(stringResource(R.string.expense_label))
                            }
                        }

                        // Category Dropdown
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.weight(1f)) {
                                CategoryDropdown(
                                    selectedCategory = state.category,
                                    categories = state.categories.map { it.name },
                                    onCategorySelected = { viewModel.onEvent(AddTransactionEvent.SelectCategory(it)) }
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            IconButton(onClick = { onNavigateToCategoryManagement(state.type) }) {
                                Icon(Icons.Default.Settings, contentDescription = stringResource(R.string.manage_categories))
                            }
                        }
                        
                        Spacer(modifier = Modifier.weight(1f)) // Push button to bottom if space allows

                        Button(
                            onClick = { viewModel.onEvent(AddTransactionEvent.SaveTransaction) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (state.isEditing) stringResource(R.string.update_transaction) else stringResource(R.string.save_transaction))
                        }
                    }
                }
            } else {
                // Portrait: Single Column
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    OutlinedTextField(
                        value = state.title,
                        onValueChange = { viewModel.onEvent(AddTransactionEvent.EnteredTitle(it)) },
                        label = { Text(stringResource(R.string.title_hint)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    // Amount + Currency Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = state.amount,
                            onValueChange = { viewModel.onEvent(AddTransactionEvent.EnteredAmount(it)) },
                            label = { Text(stringResource(R.string.amount_hint)) },
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true
                        )
                        
                        // Currency Dropdown
                        CurrencyDropdown(
                            selectedCurrencyCode = state.selectedCurrencyCode,
                            availableCurrencies = state.availableCurrencies,
                            onCurrencySelected = { viewModel.onEvent(AddTransactionEvent.SelectCurrency(it)) }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = state.type == TransactionType.INCOME,
                                onClick = { viewModel.onEvent(AddTransactionEvent.ChangeType(TransactionType.INCOME)) }
                            )
                            Text(stringResource(R.string.income_label))
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = state.type == TransactionType.EXPENSE,
                                onClick = { viewModel.onEvent(AddTransactionEvent.ChangeType(TransactionType.EXPENSE)) }
                            )
                            Text(stringResource(R.string.expense_label))
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // This calls the function defined at the bottom of this file
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.weight(1f)) {
                            CategoryDropdown(
                                selectedCategory = state.category,
                                categories = state.categories.map { it.name },
                                onCategorySelected = { viewModel.onEvent(AddTransactionEvent.SelectCategory(it)) }
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(onClick = { onNavigateToCategoryManagement(state.type) }) {
                            Icon(Icons.Default.Settings, contentDescription = stringResource(R.string.manage_categories))
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = { viewModel.onEvent(AddTransactionEvent.SaveTransaction) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (state.isEditing) stringResource(R.string.update_transaction) else stringResource(R.string.save_transaction))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryDropdown(
    selectedCategory: String,
    categories: List<String>,
    onCategorySelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth(),
            readOnly = true,
            value = getLocalizedCategoryName(selectedCategory),
            onValueChange = {},
            label = { Text(stringResource(R.string.category_hint)) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            if (categories.isEmpty()) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.no_categories_found)) },
                    onClick = { expanded = false }
                )
            } else {
                categories.forEach { category ->
                    DropdownMenuItem(
                        text = { Text(getLocalizedCategoryName(category)) },
                        onClick = {
                            onCategorySelected(category)
                            expanded = false
                        },
                        contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrencyDropdown(
    selectedCurrencyCode: String,
    availableCurrencies: List<com.finly.app.domain.model.Currency>,
    onCurrencySelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    
    val selectedCurrency = availableCurrencies.find { it.code == selectedCurrencyCode }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            modifier = Modifier
                .menuAnchor()
                .width(140.dp),
            readOnly = true,
            value = selectedCurrency?.let { 
                if (it.symbol == it.code) it.code else "${it.symbol} ${it.code}"
            } ?: selectedCurrencyCode,
            onValueChange = {},
            label = { Text(stringResource(R.string.currency_label)) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
            singleLine = true
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            if (availableCurrencies.isEmpty()) {
                DropdownMenuItem(
                    text = { Text("USD") },
                    onClick = { 
                        onCurrencySelected("USD")
                        expanded = false 
                    }
                )
            } else {
                availableCurrencies.forEach { currency ->
                    DropdownMenuItem(
                        text = { 
                            Text(currency.code)
                        },
                        onClick = {
                            onCurrencySelected(currency.code)
                            expanded = false
                        },
                        contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                    )
                }
            }
        }
    }
}