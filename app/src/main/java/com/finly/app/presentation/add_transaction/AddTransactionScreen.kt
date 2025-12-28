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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.finly.app.R
import com.finly.app.domain.model.TransactionType
import com.finly.app.common.getLocalizedCategoryName
import com.finly.app.presentation.settings.CurrencySelectionSheet
import androidx.compose.material.icons.filled.Edit
import kotlinx.coroutines.flow.collectLatest
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import com.finly.app.common.clearFocusOnTap

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionScreen(
    onNavigateUp: () -> Unit,
    viewModel: AddTransactionViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var showCurrencySheet by remember { mutableStateOf(false) }
    var showManageCategoriesSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()
    
    val focusManager = LocalFocusManager.current
    val context = LocalContext.current
    val amountFocusRequester = remember { FocusRequester() }

    if (showManageCategoriesSheet) {
        ModalBottomSheet(
            onDismissRequest = { showManageCategoriesSheet = false },
            sheetState = sheetState
        ) {
            // We can reuse the existing View Model or a new one. 
            // Since it's a separate feature, hiltViewModel() will give a fresh scoped one
            // unless we scope it to a navigation graph, but since we are in a sheet,
            // independent lifecycle is fine/expected for this "sub-screen".
            com.finly.app.presentation.manage_categories.ManageCategoriesSheet(
                initialType = state.type
            )
        }
    }

    if (showCurrencySheet) {
        ModalBottomSheet(
            onDismissRequest = { showCurrencySheet = false },
            sheetState = sheetState
        ) {
            CurrencySelectionSheet(
                allCurrencies = com.finly.app.common.CurrencyConstants.supportedCurrencies,
                // We want to show which ones are currently "available" (favorites) as selected
                selectedCurrencyCodes = state.availableCurrencies.map { it.code }.toSet(),
                onCurrencySelected = { currency ->
                    viewModel.onEvent(AddTransactionEvent.ToggleFavoriteCurrency(currency.code))
                },
                multiSelect = true,
                onDismissRequest = { showCurrencySheet = false }
            )
        }
    }

    LaunchedEffect(key1 = true) {
        viewModel.eventFlow.collectLatest { event ->
            when (event) {
                is AddTransactionViewModel.UiEvent.SaveTransaction -> onNavigateUp()
                is AddTransactionViewModel.UiEvent.ShowSnackbar -> snackbarHostState.showSnackbar(event.message)
                is AddTransactionViewModel.UiEvent.ShowSnackbarRes -> snackbarHostState.showSnackbar(context.getString(event.messageId))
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
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                            modifier = Modifier.scale(if (androidx.compose.ui.platform.LocalLayoutDirection.current == androidx.compose.ui.unit.LayoutDirection.Rtl) -1f else 1f, 1f)
                        )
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
                .clearFocusOnTap(focusManager)
                .padding(16.dp)
        ) {
            val isLandscape = maxWidth >= 600.dp
            
            if (isLandscape) {
                // Landscape: Grid-like layout
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Row 1: Title | Type Segmented Control
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = state.title,
                            onValueChange = { viewModel.onEvent(AddTransactionEvent.EnteredTitle(it)) },
                            label = { Text(stringResource(R.string.description_hint)) },
                            modifier = Modifier.weight(1f),
                            singleLine = false,
                            maxLines = 5,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            keyboardActions = KeyboardActions(
                                onNext = { amountFocusRequester.requestFocus() }
                            )
                        )

                        Box(modifier = Modifier.weight(1f)) {
                            TransactionTypeSegmentedControl(
                                selectedType = state.type,
                                onTypeSelected = { viewModel.onEvent(AddTransactionEvent.ChangeType(it)) }
                            )
                        }
                    }

                    // Row 2: Amount + Currency | Category Dropdown
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Amount + Currency (Left)
                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = state.amount,
                                onValueChange = { input -> 
                                    // Normalize Arabic numerals to English
                                    val normalized = input.map { char ->
                                        when (char) {
                                            '٠' -> '0'
                                            '١' -> '1'
                                            '٢' -> '2'
                                            '٣' -> '3'
                                            '٤' -> '4'
                                            '٥' -> '5'
                                            '٦' -> '6'
                                            '٧' -> '7'
                                            '٨' -> '8'
                                            '٩' -> '9'
                                            ',' -> '.' // Also normalize comma to dot
                                            else -> char
                                        }
                                    }.joinToString("")

                                    // Validate: Max 12 chars, Max 2 decimal places
                                    if (normalized.length <= 12 && normalized.matches(Regex("^\\d*(\\.\\d{0,2})?$"))) {
                                        viewModel.onEvent(AddTransactionEvent.EnteredAmount(normalized)) 
                                    } 
                                },
                                label = { Text(stringResource(R.string.amount_hint)) },
                                modifier = Modifier
                                    .weight(1f)
                                    .focusRequester(amountFocusRequester),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true
                            )
                            
                            CurrencyDropdown(
                                selectedCurrencyCode = state.selectedCurrencyCode,
                                availableCurrencies = state.availableCurrencies,
                                onCurrencySelected = { viewModel.onEvent(AddTransactionEvent.SelectCurrency(it)) },
                                onShowCurrencyPicker = { showCurrencySheet = true }
                            )
                        }

                        // Category (Right)
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CategoryDropdown(
                                selectedCategory = state.category,
                                categories = state.categories.filter { it.type == state.type },
                                onCategorySelected = { viewModel.onEvent(AddTransactionEvent.SelectCategory(it)) },
                                onShowCategoryManager = { showManageCategoriesSheet = true }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    // Save Button
                    Button(
                        onClick = { viewModel.onEvent(AddTransactionEvent.SaveTransaction) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (state.isEditing) stringResource(R.string.update_transaction) else stringResource(R.string.save_transaction))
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
                        label = { Text(stringResource(R.string.description_hint)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = false,
                        maxLines = 5,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        keyboardActions = KeyboardActions(
                            onNext = { amountFocusRequester.requestFocus() }
                        )
                    )

                    // Amount + Currency Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = state.amount,
                            onValueChange = { input -> 
                                // Normalize Arabic numerals to English
                                val normalized = input.map { char ->
                                    when (char) {
                                        '٠' -> '0'
                                        '١' -> '1'
                                        '٢' -> '2'
                                        '٣' -> '3'
                                        '٤' -> '4'
                                        '٥' -> '5'
                                        '٦' -> '6'
                                        '٧' -> '7'
                                        '٨' -> '8'
                                        '٩' -> '9'
                                        ',' -> '.' // Also normalize comma to dot
                                        else -> char
                                    }
                                }.joinToString("")

                                // Validate: Max 12 chars, Max 2 decimal places
                                if (normalized.length <= 12 && normalized.matches(Regex("^\\d*(\\.\\d{0,2})?$"))) {
                                    viewModel.onEvent(AddTransactionEvent.EnteredAmount(normalized)) 
                                } 
                            },
                            label = { Text(stringResource(R.string.amount_hint)) },
                            modifier = Modifier
                                .weight(1f)
                                .focusRequester(amountFocusRequester),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true
                        )
                        
                        // Currency Dropdown
                        CurrencyDropdown(
                            selectedCurrencyCode = state.selectedCurrencyCode,
                            availableCurrencies = state.availableCurrencies,
                            onCurrencySelected = { viewModel.onEvent(AddTransactionEvent.SelectCurrency(it)) },
                            onShowCurrencyPicker = { showCurrencySheet = true }
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Segmented Control (Income | Expense)
                    TransactionTypeSegmentedControl(
                        selectedType = state.type,
                        onTypeSelected = { viewModel.onEvent(AddTransactionEvent.ChangeType(it)) }
                    )

                    // Category Dropdown Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CategoryDropdown(
                            selectedCategory = state.category,
                            categories = state.categories.filter { it.type == state.type },
                            onCategorySelected = { viewModel.onEvent(AddTransactionEvent.SelectCategory(it)) },
                            onShowCategoryManager = { showManageCategoriesSheet = true }
                        )
                    }

                    Spacer(modifier = Modifier.weight(1f))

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

@Composable
fun TransactionTypeSegmentedControl(
    selectedType: TransactionType,
    onTypeSelected: (TransactionType) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Income Button
        val isIncome = selectedType == TransactionType.INCOME
        val incomeColor = if (isIncome) com.finly.app.ui.theme.IncomeGreen else MaterialTheme.colorScheme.surfaceVariant
        val incomeContentColor = if (isIncome) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
        
        Surface(
            onClick = { onTypeSelected(TransactionType.INCOME) },
            modifier = Modifier.weight(1f).fillMaxHeight(),
            shape = MaterialTheme.shapes.medium,
            color = incomeColor,
            border = if (!isIncome) androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha=0.5f)) else null
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = stringResource(R.string.income_label).uppercase(),
                    style = MaterialTheme.typography.labelLarge,
                    color = incomeContentColor
                )
            }
        }

        // Expense Button
        val isExpense = selectedType == TransactionType.EXPENSE
        val expenseColor = if (isExpense) com.finly.app.ui.theme.ExpenseRed else MaterialTheme.colorScheme.surfaceVariant
        val expenseContentColor = if (isExpense) Color.White else MaterialTheme.colorScheme.onSurfaceVariant

        Surface(
            onClick = { onTypeSelected(TransactionType.EXPENSE) },
            modifier = Modifier.weight(1f).fillMaxHeight(),
            shape = MaterialTheme.shapes.medium,
            color = expenseColor,
            border = if (!isExpense) androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha=0.5f)) else null
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = stringResource(R.string.expense_label).uppercase(),
                    style = MaterialTheme.typography.labelLarge,
                    color = expenseContentColor
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryDropdown(
    selectedCategory: String,
    categories: List<com.finly.app.domain.model.Category>,
    onCategorySelected: (String) -> Unit,
    onShowCategoryManager: () -> Unit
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
            // "Edit categories..." Option
            DropdownMenuItem(
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.manage_categories), color = MaterialTheme.colorScheme.primary)
                    }
                },
                onClick = {
                    expanded = false
                    onShowCategoryManager()
                },
                contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
            )
            HorizontalDivider()

            if (categories.isEmpty()) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.no_categories_found)) },
                    onClick = { expanded = false }
                )
            } else {
                categories.forEach { category ->
                    DropdownMenuItem(
                        text = { Text(getLocalizedCategoryName(category.name)) },
                        onClick = {
                            onCategorySelected(category.name)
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
    onCurrencySelected: (String) -> Unit,
    onShowCurrencyPicker: () -> Unit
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
            
            // "Edit currencies..." Option
            DropdownMenuItem(
                text = { 
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.edit_currencies), color = MaterialTheme.colorScheme.primary)
                    }
                },
                onClick = { 
                    expanded = false 
                    onShowCurrencyPicker()
                },
                contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
            )
            
            HorizontalDivider()
            if (availableCurrencies.isEmpty()) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.currency_usd_code)) },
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