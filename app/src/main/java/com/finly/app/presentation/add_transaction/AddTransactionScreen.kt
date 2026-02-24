@file:Suppress("COMPOSE_APPLIER_CALL_MISMATCH")

package com.finly.app.presentation.add_transaction

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.finly.app.R
import com.finly.app.common.CurrencyConstants
import com.finly.app.common.MyDateUtils
import com.finly.app.common.ForceHideSystemBarsInLandscape
import com.finly.app.presentation.components.TimePickerDialog
import com.finly.app.presentation.components.MyDatePickerDialog
import com.finly.app.common.clearFocusOnTap
import com.finly.app.common.getLocalizedCategoryName
import com.finly.app.domain.model.Category
import com.finly.app.domain.model.Currency
import com.finly.app.domain.model.TransactionType
import com.finly.app.presentation.manage_categories.ManageCategoriesSheet
import com.finly.app.presentation.settings.CurrencySelectionSheet
import com.finly.app.ui.theme.ProvideClampedDensity
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionScreen(
    onNavigateUp: () -> Unit,
    onTransactionDeleted: (Int) -> Unit,
    viewModel: AddTransactionViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var showCurrencySheet by rememberSaveable { mutableStateOf(false) }
    var showManageCategoriesSheet by rememberSaveable { mutableStateOf(false) }
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    var showTimePicker by rememberSaveable { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()
    
    val focusManager = LocalFocusManager.current
    val context = LocalContext.current
    val amountFocusRequester = remember { FocusRequester() }
    val descriptionFocusRequester = remember { FocusRequester() }

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    
    var currentFocusedField by remember { mutableStateOf(FocusedField.NONE) }

    LaunchedEffect(Unit) {
        if (!state.isEditing && !isLandscape) {
            // Small delay to ensure composition is ready
            delay(100)
            amountFocusRequester.requestFocus()
        }
    }

    if (showManageCategoriesSheet) {
        ModalBottomSheet(
            onDismissRequest = { showManageCategoriesSheet = false },
            sheetState = sheetState
        ) {
            ProvideClampedDensity {
                ForceHideSystemBarsInLandscape()
                // We can reuse the existing View Model or a new one. 
                // Since it's a separate feature, hiltViewModel() will give a fresh scoped one
                // unless we scope it to a navigation graph, but since we are in a sheet,
                // independent lifecycle is fine/expected for this "sub-screen".
                ManageCategoriesSheet(
                    initialType = state.type
                )
            }
        }
    }

    if (showCurrencySheet) {
        ModalBottomSheet(
            onDismissRequest = { showCurrencySheet = false },
            sheetState = sheetState
        ) {
            ProvideClampedDensity {
                ForceHideSystemBarsInLandscape()
                CurrencySelectionSheet(
                    allCurrencies = CurrencyConstants.supportedCurrencies,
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
    }

    if (showDatePicker) {
        MyDatePickerDialog(
            initialSelectedDateMillis = state.selectedDate,
            onConfirm = { selectedMillis ->
                viewModel.onEvent(AddTransactionEvent.SelectDate(selectedMillis))
            },
            onDismiss = { showDatePicker = false }
        )
    }

    // Time Picker Dialog
    if (showTimePicker) {
        TimePickerDialog(
            title = stringResource(R.string.time_hint),
            initialHour = state.selectedHour,
            initialMinute = state.selectedMinute,
            onConfirm = { hour, minute ->
                viewModel.onEvent(AddTransactionEvent.SelectTime(hour, minute))
                showTimePicker = false
            },
            onDismiss = { showTimePicker = false }
        )
    }

    LaunchedEffect(key1 = true) {
        viewModel.eventFlow.collectLatest { event ->
            when (event) {
                is AddTransactionViewModel.UiEvent.SaveTransaction -> onNavigateUp()
                is AddTransactionViewModel.UiEvent.DeleteTransactionSuccess -> onTransactionDeleted(event.transactionId)
                is AddTransactionViewModel.UiEvent.ShowSnackbar -> snackbarHostState.showSnackbar(event.message)
                is AddTransactionViewModel.UiEvent.ShowSnackbarRes -> snackbarHostState.showSnackbar(context.getString(event.messageId))
                is AddTransactionViewModel.UiEvent.FocusAmountField -> amountFocusRequester.requestFocus()
                is AddTransactionViewModel.UiEvent.FocusDescriptionField -> descriptionFocusRequester.requestFocus()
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
                            modifier = Modifier.scale(if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1f else 1f, 1f)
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
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Row 1: Amount + Currency | Type Segmented Control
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
                                    .focusRequester(amountFocusRequester)
                                    .onFocusChanged { if (it.isFocused) currentFocusedField = FocusedField.AMOUNT },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                                keyboardActions = KeyboardActions(onNext = { descriptionFocusRequester.requestFocus() }),
                                singleLine = true
                            )
                            
                            CurrencyDropdown(
                                selectedCurrencyCode = state.selectedCurrencyCode,
                                availableCurrencies = state.availableCurrencies,
                                onCurrencySelected = { viewModel.onEvent(AddTransactionEvent.SelectCurrency(it)) },
                                onShowCurrencyPicker = { showCurrencySheet = true }
                            )
                        }

                        Box(modifier = Modifier.weight(1f)) {
                            TransactionTypeSegmentedControl(
                                selectedType = state.type,
                                onTypeSelected = { viewModel.onEvent(AddTransactionEvent.ChangeType(it)) }
                            )
                        }
                    }

                    // Row 2: Description | Category Dropdown
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = state.title,
                            onValueChange = { viewModel.onEvent(AddTransactionEvent.EnteredTitle(it)) },
                            label = { Text(stringResource(R.string.description_hint)) },
                            modifier = Modifier
                                .weight(1f)
                                .focusRequester(descriptionFocusRequester)
                                .onFocusChanged { if (it.isFocused) currentFocusedField = FocusedField.DESCRIPTION },
                            singleLine = false,
                            maxLines = 5,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() })
                        )

                        // Category (Right)
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CategoryDropdown(
                                selectedCategory = state.category,
                                categories = state.categories.filter { it.type == state.type },
                                hasGlobalCustomCategories = state.categories.any { !it.isDefault },
                                onCategorySelected = { viewModel.onEvent(AddTransactionEvent.SelectCategory(it)) },
                                onShowCategoryManager = { showManageCategoriesSheet = true }
                            )
                        }
                    }

                    // Row 3: Date and Time Pickers
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        OutlinedTextField(
                            value = MyDateUtils.formatDatePickerDate(state.selectedDate),
                            onValueChange = {},
                            label = { Text(stringResource(R.string.date_hint)) },
                            modifier = Modifier.weight(1f).clickable { showDatePicker = true },
                            readOnly = true,
                            enabled = false,
                            colors = OutlinedTextFieldDefaults.colors(
                                disabledTextColor = MaterialTheme.colorScheme.onSurface,
                                disabledBorderColor = MaterialTheme.colorScheme.outline,
                                disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                disabledTrailingIconColor = MaterialTheme.colorScheme.onSurface
                            ),
                            trailingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = stringResource(R.string.select_date)
                                )
                            }
                        )
                        
                        OutlinedTextField(
                            value = MyDateUtils.formatTime(state.selectedHour, state.selectedMinute, context),
                            onValueChange = {},
                            label = { Text(stringResource(R.string.time_hint)) },
                            modifier = Modifier.weight(1f).clickable { showTimePicker = true },
                            readOnly = true,
                            enabled = false,
                            colors = OutlinedTextFieldDefaults.colors(
                                disabledTextColor = MaterialTheme.colorScheme.onSurface,
                                disabledBorderColor = MaterialTheme.colorScheme.outline,
                                disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                disabledTrailingIconColor = MaterialTheme.colorScheme.onSurface
                            ),
                            trailingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = stringResource(R.string.time_hint)
                                )
                            }
                        )
                    }

                    // Save Button
                    Button(
                        onClick = { viewModel.onEvent(AddTransactionEvent.SaveTransaction(currentFocusedField)) },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !state.isSaving
                    ) {
                        Text(if (state.isEditing) stringResource(R.string.update_transaction) else stringResource(R.string.save_transaction))
                    }
                }
            } else {
                // Portrait: Single Column with fixed button at bottom
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Scrollable content
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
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
                                    .focusRequester(amountFocusRequester)
                                    .onFocusChanged { if (it.isFocused) currentFocusedField = FocusedField.AMOUNT },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                                keyboardActions = KeyboardActions(onNext = { descriptionFocusRequester.requestFocus() }),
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

                        OutlinedTextField(
                            value = state.title,
                            onValueChange = { viewModel.onEvent(AddTransactionEvent.EnteredTitle(it)) },
                            label = { Text(stringResource(R.string.description_hint)) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(descriptionFocusRequester)
                                .onFocusChanged { if (it.isFocused) currentFocusedField = FocusedField.DESCRIPTION },
                            singleLine = false,
                            maxLines = 5,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() })
                        )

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
                                hasGlobalCustomCategories = state.categories.any { !it.isDefault },
                                onCategorySelected = { viewModel.onEvent(AddTransactionEvent.SelectCategory(it)) },
                                onShowCategoryManager = { showManageCategoriesSheet = true }
                            )
                        }

                        // Date Picker
                        OutlinedTextField(
                            value = MyDateUtils.formatDatePickerDate(state.selectedDate),
                            onValueChange = {},
                            label = { Text(stringResource(R.string.date_hint)) },
                            modifier = Modifier.fillMaxWidth().clickable { showDatePicker = true },
                            readOnly = true,
                            enabled = false,
                            colors = OutlinedTextFieldDefaults.colors(
                                disabledTextColor = MaterialTheme.colorScheme.onSurface,
                                disabledBorderColor = MaterialTheme.colorScheme.outline,
                                disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                disabledTrailingIconColor = MaterialTheme.colorScheme.onSurface
                            ),
                            trailingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = stringResource(R.string.select_date)
                                )
                            }
                        )

                        // Time Picker
                        OutlinedTextField(
                            value = MyDateUtils.formatTime(state.selectedHour, state.selectedMinute, context),
                            onValueChange = {},
                            label = { Text(stringResource(R.string.time_hint)) },
                            modifier = Modifier.fillMaxWidth().clickable { showTimePicker = true },
                            readOnly = true,
                            enabled = false,
                            colors = OutlinedTextFieldDefaults.colors(
                                disabledTextColor = MaterialTheme.colorScheme.onSurface,
                                disabledBorderColor = MaterialTheme.colorScheme.outline,
                                disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                disabledTrailingIconColor = MaterialTheme.colorScheme.onSurface
                            ),
                            trailingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = stringResource(R.string.time_hint)
                                )
                            }
                        )
                    }

                    // Fixed button at bottom
                    Button(
                        onClick = { viewModel.onEvent(AddTransactionEvent.SaveTransaction(currentFocusedField)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp),
                        enabled = !state.isSaving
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
    val borderColor = MaterialTheme.colorScheme.outline
    val selectedColor = MaterialTheme.colorScheme.primary
    val onSelectedColor = MaterialTheme.colorScheme.onPrimary
    val unselectedColor = Color.Transparent
    val onUnselectedColor = MaterialTheme.colorScheme.onSurfaceVariant

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
        shape = CircleShape,
        border = BorderStroke(1.dp, borderColor),
        color = unselectedColor
    ) {
        Row(
            modifier = Modifier.fillMaxSize()
        ) {
            // Income Option
            val isIncome = selectedType == TransactionType.INCOME
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(if (isIncome) selectedColor else unselectedColor)
                    .clickable { onTypeSelected(TransactionType.INCOME) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.income_label).uppercase(),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isIncome) onSelectedColor else onUnselectedColor,
                    fontWeight = if (isIncome) FontWeight.Bold else FontWeight.Normal
                )
            }

            // Divider
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(borderColor)
            )

            // Expense Option
            val isExpense = selectedType == TransactionType.EXPENSE
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(if (isExpense) selectedColor else unselectedColor)
                    .clickable { onTypeSelected(TransactionType.EXPENSE) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.expense_label).uppercase(),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isExpense) onSelectedColor else onUnselectedColor,
                    fontWeight = if (isExpense) FontWeight.Bold else FontWeight.Normal
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryDropdown(
    selectedCategory: String,
    categories: List<Category>,
    hasGlobalCustomCategories: Boolean,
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
                val defaultCategories = categories.filter { it.isDefault }
                val customCategories = categories.filter { !it.isDefault }

                // Custom Categories Section (First)
                if (customCategories.isNotEmpty()) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = stringResource(R.string.category_header_custom),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        },
                        onClick = {},
                        enabled = false,
                        contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                    )
                    customCategories.reversed().forEach { category ->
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

                if (defaultCategories.isNotEmpty() && customCategories.isNotEmpty()) {
                    HorizontalDivider()
                }

                // Default Categories Section (Second)
                if (defaultCategories.isNotEmpty()) {
                    // Only show header if there are custom categories to distinguish from (globally)
                    if (hasGlobalCustomCategories) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = stringResource(R.string.category_header_default),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            },
                            onClick = {},
                            enabled = false,
                            contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                        )
                    }
                    defaultCategories.reversed().forEach { category ->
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
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrencyDropdown(
    selectedCurrencyCode: String,
    availableCurrencies: List<Currency>,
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
