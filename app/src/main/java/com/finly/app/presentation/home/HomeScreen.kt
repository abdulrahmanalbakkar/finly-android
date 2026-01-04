package com.finly.app.presentation.home

import android.app.Activity
import android.content.res.Configuration
import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.LargeFloatingActionButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.finly.app.R
import com.finly.app.common.AppConfig
import com.finly.app.common.CurrencyConstants
import com.finly.app.common.CurrencyFormatter
import com.finly.app.common.DateUtils
import com.finly.app.common.ForceHideSystemBarsInLandscape
import com.finly.app.common.clearFocusOnTap
import com.finly.app.common.getLocalizedCategoryName
import com.finly.app.domain.model.SortOption
import com.finly.app.domain.model.Transaction
import com.finly.app.domain.model.TransactionType
import com.finly.app.presentation.home.components.TransactionItem
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Returns a localized string for the given transaction type.
 */
@Composable
private fun getLocalizedTransactionType(type: TransactionType): String {
    return when (type) {
        TransactionType.INCOME -> stringResource(R.string.income_label)
        TransactionType.EXPENSE -> stringResource(R.string.expense_label)
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    onNavigateToAddTransaction: (Int?) -> Unit,
    onNavigateToSettings: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val isEmptyState = state.currencyBalances.isEmpty()

    // Sheet State
    var showFilterSheet by rememberSaveable { mutableStateOf(false) }
    var showSortSheet by rememberSaveable { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val focusManager = LocalFocusManager.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var doubleBackToExitPressedOnce by remember { mutableStateOf(false) }

    // Snackbar for undo delete
    val snackbarHostState = remember { SnackbarHostState() }
    val lastDeletedTransaction by viewModel.lastDeletedTransaction.collectAsState()
    val undoMessage = stringResource(R.string.transaction_moved_to_trash)
    val undoActionLabel = stringResource(R.string.undo)

    // Show snackbar when transaction is deleted
    LaunchedEffect(lastDeletedTransaction) {
        lastDeletedTransaction?.let {
            val result = snackbarHostState.showSnackbar(
                message = undoMessage,
                actionLabel = undoActionLabel,
                duration = SnackbarDuration.Short
            )
            when (result) {
                SnackbarResult.ActionPerformed -> viewModel.undoDelete()
                SnackbarResult.Dismissed -> viewModel.clearLastDeleted()
            }
        }
    }

    androidx.activity.compose.BackHandler(enabled = AppConfig.enableDoubleBackToExit) {
        if (doubleBackToExitPressedOnce) {
            (context as? Activity)?.finish()
        } else {
            doubleBackToExitPressedOnce = true
            Toast.makeText(context, R.string.press_back_again_to_exit, Toast.LENGTH_SHORT).show()
            scope.launch {
                delay(2000)
                doubleBackToExitPressedOnce = false
            }
        }
    }

    if (showFilterSheet) {
        ModalBottomSheet(
            onDismissRequest = { showFilterSheet = false },
            sheetState = sheetState
        ) {
            ForceHideSystemBarsInLandscape()
            FilterBottomSheet(
                currentFilter = state.filterState,
                allCategories = state.availableCategories,
                onApply = { newFilters ->
                    viewModel.updateFilters(newFilters)
                },
                onDismiss = { showFilterSheet = false }
            )
        }
    }

    if (showSortSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSortSheet = false },
            sheetState = sheetState
        ) {
            ForceHideSystemBarsInLandscape()
            SortBottomSheet(
                currentSort = state.sortOption,
                onSortSelected = { 
                    viewModel.onSortOptionSelected(it)
                    showSortSheet = false
                }
            )
        }
    }

    // Determine orientation for conditional FAB padding
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        stringResource(R.string.dashboard_title),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    ) 
                },
                actions = {
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(Icons.Default.Settings, contentDescription = stringResource(R.string.settings_title))
                    }
                }
            )
        },
        floatingActionButton = {
            // Hide FAB while loading
            if (!state.isLoading) {
                if (isEmptyState) {
                    // Pulsing FAB for Empty State
                    val infiniteTransition = rememberInfiniteTransition(label = "fabPulse")
                    val scale by infiniteTransition.animateFloat(
                        initialValue = 1f,
                        targetValue = 1.15f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(1000, easing = LinearEasing),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "fabScale"
                    )

                    FloatingActionButton(
                        onClick = { onNavigateToAddTransaction(null) },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier
                            .scale(scale)
                            .then(if (isLandscape) Modifier.navigationBarsPadding() else Modifier)
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = stringResource(R.string.add_transaction)
                        )
                    }
                } else {
                    // Standard FAB
                    FloatingActionButton(
                        onClick = { onNavigateToAddTransaction(null) },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = if (isLandscape) Modifier.navigationBarsPadding() else Modifier
                    ) {
                        Icon(Icons.Default.Add, contentDescription = stringResource(R.string.add_transaction))
                    }
                }
            }
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .clearFocusOnTap(focusManager)
        ) {
            // Show loading indicator while data is being fetched
            if (state.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {

            val recentTransactionsTitle = if (isEmptyState) {
                null
            } else {
                val baseTitle = when (state.sortOption) {
                    SortOption.NEWEST -> stringResource(R.string.recent_transactions)
                    SortOption.OLDEST -> stringResource(R.string.title_oldest_transactions)
                    SortOption.HIGHEST_AMOUNT -> stringResource(R.string.title_highest_amount)
                    SortOption.LOWEST_AMOUNT -> stringResource(R.string.title_lowest_amount)
                }
                
                // Build title with optional count and net balance when filters are active
                if (state.hasActiveFilters) {
                    val count = state.transactions.size
                    val netBalance = state.filteredIncome - state.filteredExpense
                    val formattedNet = CurrencyFormatter.formatAmount(kotlin.math.abs(netBalance))
                    val sign = if (netBalance >= 0) "+" else "-"
                    val currencySuffix = state.selectedCurrencyFilter?.let { " $it" } ?: ""
                    "$baseTitle ($count) • $sign$formattedNet$currencySuffix"
                } else if (state.selectedCurrencyFilter != null) {
                    "$baseTitle (${state.selectedCurrencyFilter})"
                } else {
                    baseTitle
                }
            }

            if (isLandscape) {
                // Landscape Layout (Two Pane)
                Row(
                    modifier = Modifier
                        .fillMaxSize(), // Removed padding for edge-to-edge scrolling
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Left Pane: Balance Cards
                    Column(
                        modifier = Modifier
                            .weight(0.4f)
                            .fillMaxHeight()
                    ) {
                        Text(
                            stringResource(R.string.total_balance),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(start = 16.dp, top = 8.dp) // Manual padding
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(start = 16.dp, bottom = 96.dp) // start margin + bottom inset (80+16)
                        ) {
                            if (state.currencyBalances.isEmpty()) {
                                item { EmptyBalanceCard() }
                            } else {
                                items(state.currencyBalances) { currencyBalance ->
                                    CurrencyBalanceCard(
                                        currencyBalance = currencyBalance,
                                        modifier = Modifier.fillMaxWidth(),
                                        isSelected = state.selectedCurrencyFilter == currencyBalance.currency.code,
                                        isClickable = state.currencyBalances.size > 1,
                                        onClick = { viewModel.onToggleCurrencyFilter(currencyBalance.currency.code) }
                                    )
                                }
                            }
                        }
                    }

                    // Right Pane: Filters & Transactions
                    Column(
                        modifier = Modifier
                            .weight(0.6f)
                            .fillMaxHeight()
                            .clipToBounds()
                    ) {
                        if (recentTransactionsTitle != null) {
                            Text(
                                recentTransactionsTitle,
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(top = 8.dp, end = 16.dp)
                            )
                        }

                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(end = 16.dp, bottom = 96.dp)
                        ) {
                            if (!isEmptyState) {
                                item {
                                    SearchAndFilterBar(
                                        query = state.filterState.query,
                                        onQueryChange = viewModel::onSearchQueryChanged,
                                        onFilterClick = { showFilterSheet = true },
                                        onSortClick = { showSortSheet = true }
                                    )
                                }

                                if (state.filterState.types.isNotEmpty() || state.filterState.categories.isNotEmpty() || state.filterState.dateRange.first != null) {
                                    item {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        ActiveFilterChips(
                                            filterState = state.filterState,
                                            onRemoveType = viewModel::removeTypeFilter,
                                            onRemoveCategory = viewModel::removeCategoryFilter,
                                            onClearDate = viewModel::clearDateFilter
                                        )
                                    }
                                }

                                item { Spacer(modifier = Modifier.height(8.dp)) }

                                transactionListItems(
                                    transactions = state.transactions,
                                    onTransactionClick = onNavigateToAddTransaction,
                                    onDeleteTransaction = viewModel::deleteTransaction
                                )
                            } else {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 32.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            stringResource(R.string.no_transactions_title),
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Portrait Layout
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 0.dp, bottom = 8.dp) // Removed top padding
                        ) {
                            Text(
                                stringResource(R.string.total_balance),
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            if (state.currencyBalances.isEmpty()) {
                                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                                    EmptyBalanceCard()
                                }
                            } else {
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    items(state.currencyBalances) { currencyBalance ->
                                        CurrencyBalanceCard(
                                            currencyBalance = currencyBalance,
                                            modifier = Modifier.height(140.dp),
                                            isSelected = state.selectedCurrencyFilter == currencyBalance.currency.code,
                                            isClickable = state.currencyBalances.size > 1,
                                            onClick = { viewModel.onToggleCurrencyFilter(currencyBalance.currency.code) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (!isEmptyState) {
                        // Title BEFORE Search Bar
                        if (recentTransactionsTitle != null) {
                            item {
                                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(recentTransactionsTitle, style = MaterialTheme.typography.titleMedium)
                                }
                            }
                        }

                        stickyHeader {
                            Surface(
                                color = MaterialTheme.colorScheme.background,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp, top = 8.dp)) {
                                    SearchAndFilterBar(
                                        query = state.filterState.query,
                                        onQueryChange = viewModel::onSearchQueryChanged,
                                        onFilterClick = { showFilterSheet = true },
                                        onSortClick = { showSortSheet = true }
                                    )
                                }
                            }
                        }

                        item {
                            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                                if (state.filterState.types.isNotEmpty() || state.filterState.categories.isNotEmpty() || state.filterState.dateRange.first != null) {
                                    ActiveFilterChips(
                                        filterState = state.filterState,
                                        onRemoveType = viewModel::removeTypeFilter,
                                        onRemoveCategory = viewModel::removeCategoryFilter,
                                        onClearDate = viewModel::clearDateFilter
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp)) // Spacer moved outside if check
                            }
                        }

                        transactionListItems(
                            transactions = state.transactions,
                            onTransactionClick = onNavigateToAddTransaction,
                            onDeleteTransaction = viewModel::deleteTransaction,
                            itemModifier = Modifier.padding(horizontal = 16.dp)
                        )
                    } else {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    stringResource(R.string.no_transactions_title),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
            } // End of loading state check
        }
    }
}

// --- Helper Components & Search UI ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchAndFilterBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onFilterClick: () -> Unit,
    onSortClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.fillMaxWidth(),
        label = { Text(stringResource(R.string.search_transactions_hint)) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        trailingIcon = {
            Row {
                IconButton(onClick = onSortClick) {
                    Icon(Icons.AutoMirrored.Filled.Sort, contentDescription = stringResource(R.string.sort_by))
                }
                IconButton(onClick = onFilterClick) {
                    // Swapped 'Tune' for 'List' to ensure compatibility without extra dependencies
                    Icon(Icons.Default.FilterList, contentDescription = stringResource(R.string.filter_transactions_title))
                }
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
        items(filterState.types.toList()) { type ->
            InputChip(
                selected = true,
                onClick = { onRemoveType(type) },
                label = { Text(getLocalizedTransactionType(type)) },
                trailingIcon = { Icon(Icons.Default.Close, null, Modifier.size(16.dp)) }
            )
        }

        if (filterState.dateRange.first != null || filterState.dateRange.second != null) {
            item {
                InputChip(
                    selected = true,
                    onClick = { onClearDate() },
                    label = { Text(stringResource(R.string.filter_date_range)) },
                    leadingIcon = { Icon(Icons.Default.DateRange, null, Modifier.size(16.dp)) },
                    trailingIcon = { Icon(Icons.Default.Close, null, Modifier.size(16.dp)) }
                )
            }
        }

        items(filterState.categories.toList()) { cat ->
            InputChip(
                selected = true,
                onClick = { onRemoveCategory(cat) },
                label = { Text(getLocalizedCategoryName(cat)) },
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
    var tempFilter by remember { mutableStateOf(currentFilter) }
    var showDateRangePicker by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(12.dp)
            .padding(bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = stringResource(R.string.filter_transactions_title),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Text(stringResource(R.string.filter_type), style = MaterialTheme.typography.titleMedium)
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

        Text(stringResource(R.string.filter_categories), style = MaterialTheme.typography.titleMedium)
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
                    label = { Text(getLocalizedCategoryName(category)) }
                )
            }
        }

        Text(stringResource(R.string.filter_date_range), style = MaterialTheme.typography.titleMedium)
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = { showDateRangePicker = true },
                modifier = Modifier.weight(1f)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (tempFilter.dateRange.first != null || tempFilter.dateRange.second != null) {
                            val from = tempFilter.dateRange.first?.let { DateUtils.formatDatePickerDate(it) } ?: "..."
                            val to = tempFilter.dateRange.second?.let { DateUtils.formatDatePickerDate(it) } ?: "..."
                            "$from - $to"
                        } else {
                            stringResource(R.string.select_date_range)
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            
            if (tempFilter.dateRange.first != null || tempFilter.dateRange.second != null) {
                IconButton(onClick = { tempFilter = tempFilter.copy(dateRange = null to null) }) {
                    Icon(Icons.Default.Close, contentDescription = stringResource(R.string.clear_all))
                }
            }
        }

        if (showDateRangePicker) {
            val dateRangePickerState = rememberDateRangePickerState(
                initialSelectedStartDateMillis = tempFilter.dateRange.first,
                initialSelectedEndDateMillis = tempFilter.dateRange.second
            )
            DatePickerDialog(
                onDismissRequest = { showDateRangePicker = false },
                confirmButton = {
                    TextButton(
                        onClick = {
                            tempFilter = tempFilter.copy(
                                dateRange = dateRangePickerState.selectedStartDateMillis to dateRangePickerState.selectedEndDateMillis
                            )
                            showDateRangePicker = false
                        }
                    ) {
                        Text(stringResource(android.R.string.ok))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDateRangePicker = false }) {
                        Text(stringResource(R.string.cancel))
                    }
                }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 500.dp)
                ) {
                    DateRangePicker(
                        state = dateRangePickerState,
                        title = {
                            Text(
                                text = stringResource(R.string.select_date_range),
                                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 4.dp)
                            )
                        },
                        headline = {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        stringResource(R.string.date_from),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                    Text(
                                        dateRangePickerState.selectedStartDateMillis?.let {
                                            DateUtils.formatDatePickerDate(it)
                                        } ?: "...",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        stringResource(R.string.date_to),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                    Text(
                                        dateRangePickerState.selectedEndDateMillis?.let {
                                            DateUtils.formatDatePickerDate(it)
                                        } ?: "...",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = {
                    onApply(TransactionFilterState())
                    onDismiss()
                },
                modifier = Modifier.weight(1f)
            ) {
                Text(stringResource(R.string.clear_all))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Button(
                onClick = {
                    onApply(tempFilter)
                    onDismiss()
                },
                modifier = Modifier.weight(1f)
            ) {
                Text(stringResource(R.string.apply_results))
            }
        }
    }
}

// --- Existing Components ---

@Composable
fun EmptyBalanceCard() {
    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                CurrencyFormatter.formatAmount(0.0),
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

fun LazyListScope.transactionListItems(
    transactions: List<Transaction>,
    onTransactionClick: (Int) -> Unit,
    onDeleteTransaction: ((Transaction) -> Unit)? = null,
    itemModifier: Modifier = Modifier
) {
    items(
        items = transactions,
        key = { it.id }
    ) { transaction ->
        val transactionCurrency = CurrencyConstants.getCurrencyByCode(transaction.currencyCode)
        
        if (onDeleteTransaction != null) {
            Box(modifier = itemModifier) {
                SwipeableTransactionItem(
                    transaction = transaction,
                    currency = transactionCurrency,
                    onClick = { onTransactionClick(transaction.id) },
                    onDelete = { onDeleteTransaction(transaction) }
                )
            }
        } else {
            Box(modifier = itemModifier) {
                TransactionItem(
                    transaction = transaction,
                    currency = transactionCurrency,
                    onClick = { onTransactionClick(transaction.id) }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeableTransactionItem(
    transaction: Transaction,
    currency: com.finly.app.domain.model.Currency?,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { dismissValue ->
            if (dismissValue == SwipeToDismissBoxValue.EndToStart) {
                onDelete()
                true
            } else {
                false
            }
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        enableDismissFromEndToStart = true,
        backgroundContent = {
            val color by animateColorAsState(
                when (dismissState.dismissDirection) {
                    SwipeToDismissBoxValue.EndToStart -> MaterialTheme.colorScheme.error
                    SwipeToDismissBoxValue.StartToEnd -> if (isRtl) MaterialTheme.colorScheme.error else Color.Transparent
                    else -> Color.Transparent
                },
                label = "delete_background_color"
            )

            // Icon alignment based on swipe direction:
            // In RTL: StartToEnd swipe reveals right side, EndToStart reveals left side
            // In LTR: StartToEnd swipe reveals left side, EndToStart reveals right side
            val iconAlignment = when (dismissState.dismissDirection) {
                SwipeToDismissBoxValue.StartToEnd -> if (isRtl) Alignment.CenterEnd else Alignment.CenterStart
                SwipeToDismissBoxValue.EndToStart -> if (isRtl) Alignment.CenterStart else Alignment.CenterEnd
                else -> Alignment.CenterEnd
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 6.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(color)
                    .padding(horizontal = 20.dp),
                contentAlignment = iconAlignment
            ) {
                val showIcon = dismissState.dismissDirection == SwipeToDismissBoxValue.EndToStart ||
                               (isRtl && dismissState.dismissDirection == SwipeToDismissBoxValue.StartToEnd)
                
                if (showIcon) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = null,
                        tint = Color.White
                    )
                }
            }
        },
        content = {
            TransactionItem(
                transaction = transaction,
                currency = currency,
                onClick = onClick
            )
        }
    )
}

@Composable
fun TransactionList(
    transactions: List<com.finly.app.domain.model.Transaction>,
    onTransactionClick: (Int) -> Unit,
    contentPadding: PaddingValues = PaddingValues(bottom = 80.dp)
) {
    LazyColumn(
        contentPadding = contentPadding
    ) {
        transactionListItems(transactions, onTransactionClick)
    }
}

@Composable
private fun CurrencyBalanceCard(
    currencyBalance: CurrencyBalance,
    modifier: Modifier = Modifier.wrapContentWidth().wrapContentHeight(),
    isSelected: Boolean = false,
    isClickable: Boolean = false,
    onClick: () -> Unit = {}
) {
    val containerColor = if (isSelected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }

    val contentColor = if (isSelected) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Card(
        modifier = modifier.then(
            if (isClickable) Modifier.clickable { onClick() } else Modifier
        ),
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        shape = MaterialTheme.shapes.medium,
        elevation = if (isSelected) CardDefaults.cardElevation(defaultElevation = 8.dp) else CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {

            Text(
                "${currencyBalance.currency.symbol} - ${currencyBalance.currency.getDisplayName()}",
                style = MaterialTheme.typography.labelMedium,
                color = contentColor.copy(alpha = 0.8f)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = currencyBalance.currency.code,
                    style = MaterialTheme.typography.titleMedium,
                    color = contentColor.copy(alpha = 0.9f),
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                val formattedBalance = CurrencyFormatter.formatAmount(currencyBalance.balance)
                val balanceStyle = when {
                    formattedBalance.length > 10 -> MaterialTheme.typography.titleLarge
                    formattedBalance.length > 7 -> MaterialTheme.typography.headlineSmall
                    else -> MaterialTheme.typography.headlineMedium
                }

                Text(
                    text = formattedBalance,
                    style = balanceStyle,
                    color = contentColor,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text(
                        stringResource(R.string.income_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = contentColor.copy(alpha = 0.7f)
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            currencyBalance.currency.code,
                            style = MaterialTheme.typography.bodySmall,
                            color = contentColor.copy(alpha=0.9f)
                        )
                        Text(
                            CurrencyFormatter.formatAmount(currencyBalance.income),
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isSelected) contentColor else com.finly.app.ui.theme.TransactionIncomeColor,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))
                Spacer(modifier = Modifier.widthIn(min = 32.dp))

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        stringResource(R.string.expense_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = contentColor.copy(alpha = 0.7f)
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            currencyBalance.currency.code,
                            style = MaterialTheme.typography.bodySmall,
                            color = contentColor.copy(alpha=0.9f)
                        )
                        Text(
                            CurrencyFormatter.formatAmount(currencyBalance.expense),
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isSelected) contentColor else com.finly.app.ui.theme.TransactionExpenseColor,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SortBottomSheet(
    currentSort: SortOption,
    onSortSelected: (SortOption) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 32.dp)
    ) {
        Text(
            text = stringResource(R.string.sort_by),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 12.dp)
        )
        
        SortOption.values().forEach { option ->
            ListItem(
                headlineContent = {
                    Text(
                        text = when (option) {
                            SortOption.NEWEST -> stringResource(R.string.sort_newest)
                            SortOption.OLDEST -> stringResource(R.string.sort_oldest)
                            SortOption.HIGHEST_AMOUNT -> stringResource(R.string.sort_highest)
                            SortOption.LOWEST_AMOUNT -> stringResource(R.string.sort_lowest)
                        }
                    )
                },
                leadingContent = {
                    RadioButton(
                        selected = option == currentSort,
                        onClick = null // Handled by ListItem
                    )
                },
                modifier = Modifier.clickable { onSortSelected(option) },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent)
            )
        }
    }
}