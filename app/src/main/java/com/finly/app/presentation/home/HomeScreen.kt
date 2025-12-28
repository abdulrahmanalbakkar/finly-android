package com.finly.app.presentation.home

import androidx.compose.animation.core.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalFocusManager
import androidx.hilt.navigation.compose.hiltViewModel
import com.finly.app.R
import com.finly.app.common.clearFocusOnTap
import com.finly.app.common.CurrencyConstants
import com.finly.app.common.CurrencyFormatter
import com.finly.app.domain.model.TransactionType
import com.finly.app.presentation.home.components.TransactionItem
import com.finly.app.presentation.home.components.getLocalizedTransactionType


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
    var showFilterSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()
    val focusManager = LocalFocusManager.current

    if (showFilterSheet) {
        ModalBottomSheet(
            onDismissRequest = { showFilterSheet = false },
            sheetState = sheetState
        ) {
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

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        stringResource(R.string.dashboard_title),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = com.finly.app.ui.theme.IncomeGreen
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
            if (isEmptyState) {
                // Big Pulsing FAB for Empty State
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

                LargeFloatingActionButton(
                    onClick = { onNavigateToAddTransaction(null) },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.scale(scale)
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = stringResource(R.string.add_transaction),
                        modifier = Modifier.size(36.dp)
                    )
                }
            } else {
                // Standard FAB
                FloatingActionButton(
                    onClick = { onNavigateToAddTransaction(null) },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(Icons.Default.Add, contentDescription = stringResource(R.string.add_transaction))
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .clearFocusOnTap(focusManager)
        ) {
            val configuration = androidx.compose.ui.platform.LocalConfiguration.current
            val isLandscape = configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE

            val recentTransactionsTitle = if (isEmptyState) {
                null
            } else if (state.selectedCurrencyFilter != null) {
                "${stringResource(R.string.recent_transactions)} (${state.selectedCurrencyFilter})"
            } else {
                stringResource(R.string.recent_transactions)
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
                    ) {
                        if (recentTransactionsTitle != null) {
                            Text(
                                recentTransactionsTitle,
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(top = 8.dp, end = 16.dp) // Manual padding
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        if (!isEmptyState) {
                            // Search Bar
                            Column(modifier = Modifier.padding(end = 16.dp)) {
                                SearchAndFilterBar(
                                    query = state.filterState.query,
                                    onQueryChange = viewModel::onSearchQueryChanged,
                                    onFilterClick = { showFilterSheet = true }
                                )
                            }

                            // Active Chips
                            if (state.filterState.types.isNotEmpty() || state.filterState.categories.isNotEmpty() || state.filterState.dateRange.first != null) {
                                Spacer(modifier = Modifier.height(8.dp))
                                ActiveFilterChips(
                                    filterState = state.filterState,
                                    onRemoveType = viewModel::removeTypeFilter,
                                    onRemoveCategory = viewModel::removeCategoryFilter,
                                    onClearDate = viewModel::clearDateFilter,
                                    modifier = Modifier.padding(end = 16.dp)
                                )
                            }
                        }

                        if (!isEmptyState) {
                            Spacer(modifier = Modifier.height(8.dp)) // Added space
                            TransactionList(
                                transactions = state.transactions,
                                onTransactionClick = onNavigateToAddTransaction,
                                contentPadding = PaddingValues(end = 16.dp, bottom = 96.dp) // end margin + bottom inset
                            )
                        } else {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(
                                    stringResource(R.string.no_transactions_title),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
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
                                    Spacer(modifier = Modifier.height(8.dp))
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
                                        onFilterClick = { showFilterSheet = true }
                                    )
                                }
                            }
                        }

                        item {
                             // Active Chips are still useful to have under the search bar or inside sticky header?
                             // User didn't specify, but standard is under search.
                             // But since Search is sticky, chips will scroll away if here.
                             // I will keep chips here as they were.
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
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = { Text(stringResource(R.string.search_transactions_hint)) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        trailingIcon = {
            IconButton(onClick = onFilterClick) {
                // Swapped 'Tune' for 'List' to ensure compatibility without extra dependencies
                Icon(Icons.Default.FilterList, contentDescription = stringResource(R.string.filter_transactions_title))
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
    var tempFilter by remember { mutableStateOf(currentFilter) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp)
            .padding(bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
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
                    label = { Text(com.finly.app.common.getLocalizedCategoryName(category)) }
                )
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
    transactions: List<com.finly.app.domain.model.Transaction>,
    onTransactionClick: (Int) -> Unit,
    itemModifier: Modifier = Modifier
) {
    items(transactions) { transaction ->
        val transactionCurrency = CurrencyConstants.getCurrencyByCode(transaction.currencyCode)
        Box(modifier = itemModifier) {
             TransactionItem(
                transaction = transaction,
                currency = transactionCurrency,
                onClick = { onTransactionClick(transaction.id) }
            )
        }
    }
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
    modifier: Modifier = Modifier.widthIn(min = 150.dp).height(140.dp),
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
        elevation = if (isSelected) CardDefaults.cardElevation(defaultElevation = 8.dp) else CardDefaults.cardElevation(defaultElevation = 0.dp)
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

            Spacer(modifier = Modifier.height(4.dp))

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

            Spacer(modifier = Modifier.weight(1f))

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
                Spacer(modifier = Modifier.width(16.dp))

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