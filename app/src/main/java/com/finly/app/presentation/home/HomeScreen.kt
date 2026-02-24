package com.finly.app.presentation.home

import android.app.Activity
import android.content.res.Configuration
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import android.content.Intent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.gestures.detectTapGestures


import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned

import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.finly.app.R
import com.finly.app.common.AppConfig
import com.finly.app.common.CurrencyFormatter
import com.finly.app.common.ForceHideSystemBarsInLandscape
import com.finly.app.common.PeriodUtils
import com.finly.app.common.clearFocusOnTap
import com.finly.app.domain.model.PeriodSelection
import com.finly.app.domain.model.SortOption
import com.finly.app.presentation.home.components.ActiveFilterChips
import com.finly.app.presentation.home.components.CurrencyBalanceCard
import com.finly.app.presentation.home.components.EmptyBalanceCard
import com.finly.app.presentation.home.components.FabSpotlightOverlay
import com.finly.app.presentation.home.components.FilterBottomSheet
import com.finly.app.presentation.home.components.SearchAndFilterBar
import com.finly.app.presentation.home.components.SelectionSummaryBar
import com.finly.app.presentation.home.components.SortBottomSheet
import com.finly.app.presentation.home.components.transactionListItems
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    onNavigateToAddTransaction: (Int?) -> Unit,
    onNavigateToTransactionDetails: (Int, List<Int>) -> Unit,
    onNavigateToSettings: (Boolean) -> Unit,
    onNavigateToDeletedItems: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
    savedStateHandle: androidx.lifecycle.SavedStateHandle? = null
) {
    val state by viewModel.state.collectAsState()
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    val transactionListState = rememberLazyListState()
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
    var revealedTransactionId by rememberSaveable { mutableStateOf<Int?>(null) }
    var revealedTransactionDirection by rememberSaveable { mutableStateOf<com.finly.app.presentation.components.DragValue?>(null) }

    // Close revealed item when scrolling starts
    LaunchedEffect(transactionListState.isScrollInProgress) {
        if (transactionListState.isScrollInProgress && revealedTransactionId != null) {
            revealedTransactionId = null
            revealedTransactionDirection = null
        }
    }

    // Helper to clear reveal state
    val clearRevealState = {
        if (revealedTransactionId != null) {
            revealedTransactionId = null
            revealedTransactionDirection = null
        }
    }

    // Monitor sheet state to close revealed item
    LaunchedEffect(showFilterSheet, showSortSheet, showPeriodSheet) {
        if (showFilterSheet || showSortSheet || showPeriodSheet) {
            clearRevealState()
        }
    }

    // Monitor keyboard visibility to close revealed item
    val density = androidx.compose.ui.platform.LocalDensity.current
    val isImeVisible = WindowInsets.ime.getBottom(density) > 0
    LaunchedEffect(isImeVisible) {
        if (isImeVisible) {
            clearRevealState()
        }
    }

    // Monitor filter/sort/period/currency changes to close revealed item
    LaunchedEffect(
        state.filterState,
        state.sortOption,
        state.selectedPeriod,
        state.selectedCurrencyFilter
    ) {
        clearRevealState()
    }

    // Wrap navigation callbacks to clear reveal state
    val onNavigateToAddTransactionWrapped: (Int?) -> Unit = { id ->
        clearRevealState()
        onNavigateToAddTransaction(id)
    }
    
    val onNavigateToTransactionDetailsWrapped: (Int, List<Int>) -> Unit = { id, ids ->
        clearRevealState()
        onNavigateToTransactionDetails(id, ids)
    }

    val onNavigateToSettingsWrapped: (Boolean) -> Unit = { b ->
        clearRevealState()
        onNavigateToSettings(b)
    }

    val onNavigateToDeletedItemsWrapped: () -> Unit = {
        clearRevealState()
        onNavigateToDeletedItems()
    }

    // Snackbar for deleted transaction notification
    val lastDeletedTransactions by viewModel.lastDeletedTransactions.collectAsState()
    val deletedMessage = stringResource(R.string.transaction_moved_to_trash)
    val undoLabel = stringResource(R.string.undo)
    var showDeletedSnackbar by remember { mutableStateOf(false) }

    // Handle external deletion (e.g. from Edit screen)
    if (savedStateHandle != null) {
        val deletedTransactionId by savedStateHandle.getStateFlow<Int?>(
            "deleted_transaction_id",
            null
        ).collectAsState()
        LaunchedEffect(deletedTransactionId) {
            deletedTransactionId?.let { id ->
                viewModel.onExternalTransactionDeleted(id)
                savedStateHandle.remove<Int>("deleted_transaction_id")
            }
        }
    }

    // Show snackbar when transaction is deleted
    LaunchedEffect(lastDeletedTransactions) {
        showDeletedSnackbar = lastDeletedTransactions.isNotEmpty()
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

    BackHandler(enabled = AppConfig.enableDoubleBackToExit) {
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

    // Handle back press to exit selection mode (takes precedence over double-back-to-exit)
    BackHandler(enabled = state.isSelectionMode) {
        viewModel.clearSelection()
    }

    if (showFilterSheet) {
        val topPadding = if (!isLandscape) {
            WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 64.dp
        } else {
            0.dp
        }

        ModalBottomSheet(
            onDismissRequest = { showFilterSheet = false },
            sheetState = sheetState,
            modifier = Modifier.padding(top = topPadding)
        ) {
            com.finly.app.ui.theme.ProvideClampedDensity {
                ForceHideSystemBarsInLandscape()
                FilterBottomSheet(
                    currentFilter = state.filterState,
                    allCategories = state.availableCategories,
                    onGetFilteredCount = viewModel::getFilteredTransactionCount,
                    onApply = { newFilters ->
                        viewModel.updateFilters(newFilters)
                    },
                    onDismiss = {
                        scope.launch {
                            sheetState.hide()
                            if (!sheetState.isVisible) {
                                showFilterSheet = false
                            }
                        }
                    }
                )
            }
        }
    }

    if (showSortSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSortSheet = false },
            sheetState = sheetState
        ) {
            com.finly.app.ui.theme.ProvideClampedDensity {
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
    }

    if (showPeriodSheet) {
        ModalBottomSheet(
            onDismissRequest = { showPeriodSheet = false },
            sheetState = sheetState
        ) {
            com.finly.app.ui.theme.ProvideClampedDensity {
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
                    onSetPeriodType = { viewModel.setPeriodType(it) },
                    onSetPeriodStartDayOfWeek = { viewModel.setPeriodStartDayOfWeek(it) },
                    onSetPeriodStartDayOfMonth = { viewModel.setPeriodStartDayOfMonth(it) },
                    onSetPeriodAnchorDate = { viewModel.setPeriodAnchorDate(it) },
                    onSetPeriodLength = { viewModel.setPeriodLength(it) }
                )
            }
        }
    }

    // Determine orientation for conditional FAB padding


    // Compute period label in UI layer so it updates when locale changes
    // We use configuration.locales as a key to force recomputation on language change
    val periodBoundaries = state.periodBoundaries
    val periodType = state.periodType
    val selectedPeriod = state.selectedPeriod
    val localePeriodLabel =
        remember(periodBoundaries, periodType, selectedPeriod, configuration.locales) {
            when {
                selectedPeriod is PeriodSelection.AllTime -> ""
                periodBoundaries == null -> ""
                selectedPeriod is PeriodSelection.CustomRange -> {
                    PeriodUtils.formatPeriodRange(periodBoundaries.first, periodBoundaries.second)
                }

                else -> {
                    PeriodUtils.getPeriodLabel(
                        periodType,
                        periodBoundaries.first,
                        periodBoundaries.second
                    )
                }
            }
        }

    var containerHeightPx by remember { androidx.compose.runtime.mutableFloatStateOf(0f) }

    Box(modifier = Modifier.fillMaxSize()
        .onGloballyPositioned { containerHeightPx = it.size.height.toFloat() }
        .pointerInput(Unit) {
            detectTapGestures(onTap = {
                clearRevealState()
            })
        }
    ) {
        Scaffold(
            topBar = {
                // Wrap TopAppBar content in a Box to catch taps
                Box(modifier = Modifier.pointerInput(Unit) {
                    detectTapGestures(onTap = { clearRevealState() })
                }) {
                    TopAppBar(
                        title = {
                            Text(
                                stringResource(R.string.dashboard_title),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                scope.launch {
                                    transactionListState.animateScrollToItem(0)
                                }
                            }
                        )
                    },
                    actions = {
                        IconButton(onClick = { onNavigateToSettingsWrapped(false) }) {
                            Icon(
                                Icons.Default.Settings,
                                contentDescription = stringResource(R.string.settings_title)
                            )
                        }
                    }
                )
                  } // End of TopAppBar Box wrapper
            },
            floatingActionButton = {
                // Hide FAB while loading or in selection mode
                AnimatedVisibility(
                    visible = !state.isLoading && !state.isSelectionMode,
                    enter = scaleIn() + fadeIn(),
                    exit = scaleOut() + fadeOut()
                ) {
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
                                onNavigateToAddTransactionWrapped(null)
                            },
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier
                                .scale(scale)
                                .then(if (isLandscape) Modifier.padding(end = with(LocalDensity.current) { WindowInsets.navigationBars.getRight(this, LayoutDirection.Ltr).toDp() }) else Modifier)
                        ) {
                            Icon(
                                Icons.Default.Add,
                                contentDescription = stringResource(R.string.add_transaction)
                            )
                        }
                    } else {
                        // Standard FAB
                        FloatingActionButton(
                            onClick = { onNavigateToAddTransactionWrapped(null) },
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            modifier = if (isLandscape) Modifier.padding(end = with(LocalDensity.current) { WindowInsets.navigationBars.getRight(this, LayoutDirection.Ltr).toDp() }) else Modifier
                        ) {
                            Icon(
                                Icons.Default.Add,
                                contentDescription = stringResource(R.string.add_transaction)
                            )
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
                                Text(undoLabel, fontWeight = FontWeight.Bold ,color = MaterialTheme.colorScheme.inverseOnSurface)
                            }
                        }
                    ) {
                        Row(
                            modifier = Modifier.clickable {
                                showDeletedSnackbar = false
                                viewModel.clearLastDeleted()
                                onNavigateToDeletedItemsWrapped()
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
                        val formattedNet =
                            CurrencyFormatter.formatAmount(kotlin.math.abs(netBalance))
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
                            val balanceTitleText =
                                if (state.selectedPeriod is PeriodSelection.AllTime || localePeriodLabel.isEmpty()) {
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
                                contentPadding = PaddingValues(
                                    start = 16.dp,
                                    bottom = 96.dp
                                ) // start margin + bottom inset (80+16)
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
                                            onClick = {
                                                viewModel.onToggleCurrencyFilter(
                                                    currencyBalance.currency.code
                                                )
                                            }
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
                                state = transactionListState,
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

                                    if (state.filterState.types.isNotEmpty() || state.filterState.categories.isNotEmpty() || state.filterState.amountRange.first != null || state.filterState.amountRange.second != null) {
                                        item {
                                            Spacer(modifier = Modifier.height(8.dp))
                                            ActiveFilterChips(
                                                filterState = state.filterState,
                                                onRemoveType = viewModel::removeTypeFilter,
                                                onRemoveCategory = viewModel::removeCategoryFilter,
                                                onClearAmountRange = viewModel::clearAmountRangeFilter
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
                                                onNavigateToTransactionDetailsWrapped(id, state.transactions.map { it.id })
                                            }
                                        },
                                        onDeleteTransaction = { transaction ->
                                            viewModel.deleteTransaction(transaction)
                                            if (revealedTransactionId == transaction.id) {
                                                revealedTransactionId = null
                                                revealedTransactionDirection = null
                                            }
                                        },
                                        onEditTransaction = onNavigateToAddTransactionWrapped,
                                        showSwipeHint = state.showSwipeDeleteHint,
                                        onSwipeHintShown = viewModel::onSwipeDeleteHintShown,
                                        isSelectionMode = state.isSelectionMode,
                                        selectedIds = state.selectedTransactionIds,
                                        onLongClick = viewModel::onTransactionLongPress,
                                        onSelectionToggle = viewModel::onTransactionSelectionToggle,
                                        revealedTransactionId = revealedTransactionId,
                                        revealedTransactionDirection = revealedTransactionDirection,
                                        onRevealTransaction = { id, direction -> 
                                            revealedTransactionId = id
                                            revealedTransactionDirection = direction
                                        }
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
                        state = transactionListState,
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
                                val balanceTitleText =
                                    if (state.selectedPeriod is PeriodSelection.AllTime || localePeriodLabel.isEmpty()) {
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
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState())
                                            .height(IntrinsicSize.Max)
                                    ) {
                                        Spacer(modifier = Modifier.width(4.dp))
                                        state.currencyBalances.forEach { currencyBalance ->
                                            CurrencyBalanceCard(
                                                currencyBalance = currencyBalance,
                                                modifier = Modifier
                                                    .fillMaxHeight()
                                                    .heightIn(min = 100.dp),
                                                isSelected = state.selectedCurrencyFilter == currencyBalance.currency.code,
                                                isClickable = state.currencyBalances.size > 1,
                                                onClick = {
                                                    viewModel.onToggleCurrencyFilter(
                                                        currencyBalance.currency.code
                                                    )
                                                }
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(4.dp))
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
                                        Text(
                                            recentTransactionsTitle,
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                    }
                                }
                            }

                            stickyHeader {
                                Surface(
                                    color = MaterialTheme.colorScheme.background,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(
                                            start = 16.dp,
                                            end = 16.dp,
                                            bottom = 8.dp,
                                            top = 4.dp
                                        )
                                    ) {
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
                                    if (state.filterState.types.isNotEmpty() || state.filterState.categories.isNotEmpty() || state.filterState.amountRange.first != null || state.filterState.amountRange.second != null) {
                                        ActiveFilterChips(
                                            filterState = state.filterState,
                                            onRemoveType = viewModel::removeTypeFilter,
                                            onRemoveCategory = viewModel::removeCategoryFilter,
                                            onClearAmountRange = viewModel::clearAmountRangeFilter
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
                                        onNavigateToTransactionDetailsWrapped(id, state.transactions.map { it.id })
                                    }
                                },
                                onDeleteTransaction = { transaction ->
                                    viewModel.deleteTransaction(transaction)
                                    if (revealedTransactionId == transaction.id) {
                                        revealedTransactionId = null
                                        revealedTransactionDirection = null
                                    }
                                },
                                onEditTransaction = onNavigateToAddTransaction,
                                itemModifier = Modifier.padding(horizontal = 16.dp),
                                showSwipeHint = state.showSwipeDeleteHint,
                                onSwipeHintShown = viewModel::onSwipeDeleteHintShown,
                                isSelectionMode = state.isSelectionMode,
                                selectedIds = state.selectedTransactionIds,
                                onLongClick = viewModel::onTransactionLongPress,
                                onSelectionToggle = viewModel::onTransactionSelectionToggle,
                                revealedTransactionId = revealedTransactionId,
                                revealedTransactionDirection = revealedTransactionDirection,
                                onRevealTransaction = { id, direction -> 
                                    revealedTransactionId = id
                                    revealedTransactionDirection = direction
                                }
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

        // FAB Spotlight Overlay for first-time users - placed outside Scaffold to cover entire screen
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

        var showDeleteDialog by remember { mutableStateOf(false) }

        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = { Text(stringResource(R.string.move_to_trash_title)) },
                text = { Text(stringResource(R.string.move_to_trash_message)) },
                confirmButton = {
                    TextButton(
                        onClick = {
                            viewModel.deleteSelectedTransactions()
                            showDeleteDialog = false
                        }
                    ) {
                        Text(stringResource(R.string.move_to_trash_confirm), color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteDialog = false }) {
                        Text(stringResource(R.string.cancel))
                    }
                }
            )
        }

        AnimatedVisibility(
            visible = state.isSelectionMode,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(16.dp)
        ) {
            SelectionSummaryBar(
                transactions = state.transactions,
                selectedIds = state.selectedTransactionIds,
                onClear = viewModel::clearSelection,
                onSelectAll = viewModel::selectAllTransactions,
                onDelete = { showDeleteDialog = true },
                onShare = {
                    val selectedTransactions = state.transactions.filter { it.id in state.selectedTransactionIds }
                    val summary = selectedTransactions.joinToString("\n") { transaction ->
                        val amount = CurrencyFormatter.formatAmount(transaction.amount)
                        "${transaction.title}: $amount ${transaction.currencyCode}"
                    }
                    
                    val sendIntent = Intent().apply {
                        action = Intent.ACTION_SEND
                        putExtra(Intent.EXTRA_TEXT, summary)
                        type = "text/plain"
                    }
                    val shareIntent = Intent.createChooser(sendIntent, null)
                    context.startActivity(shareIntent)
                },
                containerHeightPx = containerHeightPx
            )
        }
    }
}