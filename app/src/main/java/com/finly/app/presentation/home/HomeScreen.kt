package com.finly.app.presentation.home

import android.app.Activity
import android.content.res.Configuration
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.finly.app.R
import com.finly.app.common.AppConfig
import com.finly.app.common.CurrencyFormatter
import com.finly.app.common.ForceHideSystemBarsInLandscape
import com.finly.app.common.PeriodUtils
import com.finly.app.common.clearFocusOnTap
import com.finly.app.common.getLocalizedCategoryName
import com.finly.app.domain.model.PeriodSelection
import com.finly.app.domain.model.SortOption
import com.finly.app.domain.model.Transaction
import com.finly.app.domain.model.TransactionType
import com.finly.app.presentation.components.SwipeActions
import com.finly.app.presentation.components.SwipeHintDirection
import com.finly.app.presentation.components.SwipeableItemWrapper
import com.finly.app.presentation.components.TransactionCard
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
    onNavigateToTransactionDetails: (Int) -> Unit,
    onNavigateToSettings: (Boolean) -> Unit,
    onNavigateToDeletedItems: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
    savedStateHandle: androidx.lifecycle.SavedStateHandle? = null
) {
    val state by viewModel.state.collectAsState()
    val isEmptyState = state.currencyBalances.isEmpty()

    // Sheet State
    var showFilterSheet by rememberSaveable { mutableStateOf(false) }
    var showSortSheet by rememberSaveable { mutableStateOf(false) }
    var showPeriodSheet by rememberSaveable { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val focusManager = LocalFocusManager.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var doubleBackToExitPressedOnce by remember { mutableStateOf(false) }

    // Snackbar for deleted transaction notification
    val lastDeletedTransaction by viewModel.lastDeletedTransaction.collectAsState()
    val deletedMessage = stringResource(R.string.transaction_moved_to_trash)
    val undoLabel = stringResource(R.string.undo)
    var showDeletedSnackbar by remember { mutableStateOf(false) }

    // Handle external deletion (e.g. from Edit screen)
    if (savedStateHandle != null) {
        val deletedTransactionId by savedStateHandle.getStateFlow<Int?>("deleted_transaction_id", null).collectAsState()
        LaunchedEffect(deletedTransactionId) {
            deletedTransactionId?.let { id ->
                viewModel.onExternalTransactionDeleted(id)
                savedStateHandle.remove<Int>("deleted_transaction_id")
            }
        }
    }

    // Show snackbar when transaction is deleted
    LaunchedEffect(lastDeletedTransaction) {
        showDeletedSnackbar = lastDeletedTransaction != null
    }

    // Auto-dismiss snackbar after delay
    LaunchedEffect(showDeletedSnackbar) {
        if (showDeletedSnackbar) {
            delay(4000)
            showDeletedSnackbar = false
            viewModel.clearLastDeleted()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            viewModel.clearLastDeleted()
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

    if (showPeriodSheet) {
        ModalBottomSheet(
            onDismissRequest = { showPeriodSheet = false },
            sheetState = sheetState
        ) {
            ForceHideSystemBarsInLandscape()
            PeriodSelectorSheet(
                currentSelection = state.selectedPeriod,
                periodType = state.periodType,
                periodStartDayOfMonth = state.periodStartDayOfMonth,
                periodStartDayOfWeek = state.periodStartDayOfWeek,
                periodLength = state.periodLength,
                periodAnchorDate = state.periodAnchorDate,
                onSelect = { viewModel.onPeriodSelected(it) },
                onNavigatePrevious = { viewModel.onNavigateToPreviousPeriod() },
                onNavigateNext = { viewModel.onNavigateToNextPeriod() },
                onDismiss = { showPeriodSheet = false },
                onNavigateToSettings = { onNavigateToSettings(true) }
            )
        }
    }

    // Determine orientation for conditional FAB padding
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    // Compute period label in UI layer so it updates when locale changes
    // We use configuration.locales as a key to force recomputation on language change
    val periodBoundaries = state.periodBoundaries
    val periodType = state.periodType
    val selectedPeriod = state.selectedPeriod
    val localePeriodLabel = remember(periodBoundaries, periodType, selectedPeriod, configuration.locales) {
        when {
            selectedPeriod is PeriodSelection.AllTime -> ""
            periodBoundaries == null -> ""
            selectedPeriod is PeriodSelection.CustomRange -> {
                PeriodUtils.formatPeriodRange(periodBoundaries.first, periodBoundaries.second)
            }
            else -> {
                PeriodUtils.getPeriodLabel(periodType, periodBoundaries.first, periodBoundaries.second)
            }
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
                        color = MaterialTheme.colorScheme.primary
                    ) 
                },
                actions = {
                    IconButton(onClick = { onNavigateToSettings(false) }) {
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
                        onClick = {
                            // Dismiss spotlight if showing before navigating
                            if (state.showFabSpotlight) {
                                viewModel.onFabSpotlightShown()
                            }
                            onNavigateToAddTransaction(null)
                        },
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
            // Custom snackbar: tap message to view trash, action button to undo
            AnimatedVisibility(
                visible = showDeletedSnackbar,
                enter = fadeIn() + slideInVertically { it },
                exit = fadeOut() + slideOutVertically { it }
            ) {
                Snackbar(
                    modifier = Modifier.padding(16.dp),
                    action = {
                        TextButton(onClick = {
                            showDeletedSnackbar = false
                            viewModel.undoDelete()
                        }) {
                            Text(undoLabel)
                        }
                    }
                ) {
                    Row(
                        modifier = Modifier.clickable {
                            showDeletedSnackbar = false
                            viewModel.clearLastDeleted()
                            onNavigateToDeletedItems()
                        },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(text = deletedMessage)
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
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
                
                val count = state.transactions.size
                
                // Build title with count and optional net balance when filters are active
                if (state.hasActiveFilters) {
                    val netBalance = state.filteredIncome - state.filteredExpense
                    val formattedNet = CurrencyFormatter.formatAmount(kotlin.math.abs(netBalance))
                    val sign = if (netBalance >= 0) "+" else "-"
                    val currencySuffix = state.selectedCurrencyFilter?.let { " $it" } ?: ""
                    "$baseTitle ($count) $sign$formattedNet$currencySuffix"
                } else if (state.selectedCurrencyFilter != null) {
                    "$baseTitle ($count) (${state.selectedCurrencyFilter})"
                } else {
                    "$baseTitle ($count)"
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
                        // Dynamic balance title - tappable for period selection
                        val balanceTitleText = if (state.selectedPeriod is PeriodSelection.AllTime || localePeriodLabel.isEmpty()) {
                            stringResource(R.string.total_balance)
                        } else {
                            stringResource(R.string.period_balance, localePeriodLabel)
                        }
                        Row(
                            modifier = Modifier
                                .clickable { showPeriodSheet = true }
                                .padding(start = 16.dp, top = 8.dp, end = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                balanceTitleText,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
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

                                if (state.filterState.types.isNotEmpty() || state.filterState.categories.isNotEmpty()) {
                                    item {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        ActiveFilterChips(
                                            filterState = state.filterState,
                                            onRemoveType = viewModel::removeTypeFilter,
                                            onRemoveCategory = viewModel::removeCategoryFilter
                                        )
                                    }
                                }

                                item { Spacer(modifier = Modifier.height(8.dp)) }

                                transactionListItems(
                                    transactions = state.transactions,
                                    onTransactionClick = { id -> 
                                        if (state.isSelectionMode) {
                                            viewModel.onTransactionSelectionToggle(id)
                                        } else {
                                            onNavigateToTransactionDetails(id)
                                        }
                                    },
                                    onDeleteTransaction = viewModel::deleteTransaction,
                                    onEditTransaction = onNavigateToAddTransaction,
                                    showSwipeHint = state.showSwipeDeleteHint,
                                    onSwipeHintShown = viewModel::onSwipeDeleteHintShown,
                                    isSelectionMode = state.isSelectionMode,
                                    selectedIds = state.selectedTransactionIds,
                                    onLongClick = viewModel::onTransactionLongPress,
                                    onSelectionToggle = viewModel::onTransactionSelectionToggle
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
                    contentPadding = PaddingValues(bottom = 80.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 0.dp, bottom = 8.dp) // Removed top padding
                        ) {
                            // Dynamic balance title - tappable for period selection
                            val balanceTitleText = if (state.selectedPeriod is PeriodSelection.AllTime || localePeriodLabel.isEmpty()) {
                                stringResource(R.string.total_balance)
                            } else {
                                stringResource(R.string.period_balance, localePeriodLabel)
                            }
                            Row(
                                modifier = Modifier
                                    .clickable { showPeriodSheet = true }
                                    .padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    balanceTitleText,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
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
                                Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp, top = 4.dp)) {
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
                            Column {
                                if (state.filterState.types.isNotEmpty() || state.filterState.categories.isNotEmpty()) {
                                    ActiveFilterChips(
                                        filterState = state.filterState,
                                        onRemoveType = viewModel::removeTypeFilter,
                                        onRemoveCategory = viewModel::removeCategoryFilter
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp)) // Spacer moved outside if check
                            }
                        }

                        transactionListItems(
                            transactions = state.transactions,
                            onTransactionClick = { id -> 
                                if (state.isSelectionMode) {
                                    viewModel.onTransactionSelectionToggle(id)
                                } else {
                                    onNavigateToTransactionDetails(id)
                                }
                            },
                            onDeleteTransaction = viewModel::deleteTransaction,
                            onEditTransaction = onNavigateToAddTransaction,
                            itemModifier = Modifier.padding(horizontal = 16.dp),
                            showSwipeHint = state.showSwipeDeleteHint,
                            onSwipeHintShown = viewModel::onSwipeDeleteHintShown,
                            isSelectionMode = state.isSelectionMode,
                            selectedIds = state.selectedTransactionIds,
                            onLongClick = viewModel::onTransactionLongPress,
                            onSelectionToggle = viewModel::onTransactionSelectionToggle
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

            // FAB Spotlight Overlay for first-time users
            if (state.showFabSpotlight) {
                FabSpotlightOverlay(
                    onDismiss = {
                        viewModel.onFabSpotlightShown()
                    },
                    onFabClick = {
                        viewModel.onFabSpotlightShown()
                        onNavigateToAddTransaction(null)
                    },
                    isLandscape = isLandscape
                )
            }

            AnimatedVisibility(
                visible = state.isSelectionMode,
                enter = slideInVertically { it } + fadeIn(),
                exit = slideOutVertically { it } + fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
            ) {
                SelectionSummaryBar(
                    transactions = state.transactions,
                    selectedIds = state.selectedTransactionIds,
                    onClear = viewModel::clearSelection
                )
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
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 16.dp)
    ) {
        items(filterState.types.toList()) { type ->
            InputChip(
                selected = true,
                onClick = { onRemoveType(type) },
                label = { Text(getLocalizedTransactionType(type)) },
                trailingIcon = { Icon(Icons.Default.Close, null, Modifier.size(16.dp)) }
            )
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
    onEditTransaction: ((Int) -> Unit)? = null,
    itemModifier: Modifier = Modifier,
    showSwipeHint: Boolean = false,
    onSwipeHintShown: () -> Unit = {},
    isSelectionMode: Boolean = false,
    selectedIds: Set<Int> = emptySet(),
    onLongClick: (Int) -> Unit = {},
    onSelectionToggle: (Int) -> Unit = {}
) {
    itemsIndexed(
        items = transactions,
        key = { _, transaction -> transaction.id }
    ) { index, transaction ->
        val isFirstItem = index == 0
        val isSelected = selectedIds.contains(transaction.id)
        
        // Disable swipe actions in selection mode
        val canSwipe = !isSelectionMode && (onDeleteTransaction != null || onEditTransaction != null)
        
        if (canSwipe) {
            Box(modifier = itemModifier.animateItem()) {
                SwipeableItemWrapper(
                    leftAction = onDeleteTransaction?.let {
                        SwipeActions.delete(
                            onDelete = { it(transaction) }
                        )
                    },
                    rightAction = onEditTransaction?.let {
                        SwipeActions.edit(
                            onEdit = { it(transaction.id) }
                        )
                    },
                    showSwipeHint = showSwipeHint && isFirstItem,
                    hintDirection = SwipeHintDirection.BOTH,
                    onHintShown = onSwipeHintShown
                ) {
                    TransactionCard(
                        transaction = transaction,
                        isSelected = isSelected,
                        onClick = { onTransactionClick(transaction.id) },
                        onLongClick = { onLongClick(transaction.id) }
                    )
                }
            }
        } else {
            Box(modifier = itemModifier.animateItem()) {
                TransactionCard(
                    transaction = transaction,
                    isSelected = isSelected,
                    onClick = { 
                        if (isSelectionMode) {
                            onSelectionToggle(transaction.id)
                        } else {
                            onTransactionClick(transaction.id) // Caller handles normal click vs toggle logic, but we added logic here too
                        }
                    },
                    onLongClick = { onLongClick(transaction.id) }
                )
            }
        }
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

                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = formattedBalance,
                        style = balanceStyle,
                        color = contentColor,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                }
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
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 8.dp)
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

/**
 * A spotlight overlay that darkens the screen and highlights the FAB area.
 * Used to draw attention to the "Add Transaction" button for first-time users.
 */
@Composable
private fun FabSpotlightOverlay(
    onDismiss: () -> Unit,
    onFabClick: () -> Unit,
    isLandscape: Boolean,
    modifier: Modifier = Modifier
) {
    // FAB size and position constants (matches Material3 FAB defaults)
    val fabSize = 56.dp
    val fabMargin = 16.dp
    val spotlightRadius = 40.dp // Slightly larger than FAB for breathing room

    Box(
        modifier = modifier
            .fillMaxSize()
            .clickable(
                indication = null,
                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
            ) { onDismiss() }
    ) {
        // Semi-transparent dark overlay with a cut-out circle for the FAB
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = 0.99f } // Required for BlendMode.Clear to work
        ) {
            // Calculate FAB center position (bottom-right corner)
            val fabCenterX = size.width - fabMargin.toPx() - (fabSize.toPx() / 2)
            val fabCenterY = size.height - fabMargin.toPx() - (fabSize.toPx() / 2)

            // Draw dark overlay
            drawRect(
                color = Color.Black.copy(alpha = 0.7f),
                size = size
            )

            // Cut out a circle where the FAB is
            drawCircle(
                color = Color.Transparent,
                radius = spotlightRadius.toPx(),
                center = Offset(fabCenterX, fabCenterY),
                blendMode = BlendMode.Clear
            )
        }

        // Tooltip card positioned above the FAB
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    end = fabMargin,
                    bottom = fabMargin + fabSize + 16.dp
                ),
            contentAlignment = Alignment.BottomEnd
        ) {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Text(
                    text = stringResource(R.string.fab_spotlight_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
            }
        }

        // Clickable FAB area (transparent but captures clicks)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    end = fabMargin,
                    bottom = fabMargin
                ),
            contentAlignment = Alignment.BottomEnd
        ) {
            Box(
                modifier = Modifier
                    .size(fabSize)
                    .clickable(
                        indication = null,
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                    ) { onFabClick() }
            )
        }
    }
}

@Composable
fun SelectionSummaryBar(
    transactions: List<Transaction>,
    selectedIds: Set<Int>,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.wrapContentWidth(), // Reduced width to avoid overlapping FAB
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface, // Distinct from primary green (selection)
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Close button on the left
            IconButton(
                onClick = onClear,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Clear Selection",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Summary info
            Column(modifier = Modifier.weight(1f)) {
                val groups = transactions
                    .filter { it.id in selectedIds }
                    .groupBy { it.currencyCode }
                    .toList()
                    .take(3)

                groups.forEach { (currency, items) ->
                    val income = items.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
                    val expense = items.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
                    val net = income - expense
                    val sign = if (net >= 0) "+" else "-"
                    
                    // Force LTR layout for the arithmetic part to ensure signs are on the left
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "$sign${CurrencyFormatter.formatAmount(kotlin.math.abs(net))}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary // Link to selection via text color
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = currency,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "(${items.size})",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            }
        }
    }
}