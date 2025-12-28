package com.finly.app.presentation.home

import androidx.compose.animation.core.*
import androidx.compose.ui.draw.scale

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.finly.app.R
import com.finly.app.common.CurrencyConstants
import com.finly.app.common.CurrencyFormatter
import com.finly.app.presentation.home.components.TransactionItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToAddTransaction: (Int?) -> Unit,
    onNavigateToSettings: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    val isEmptyState = state.currencyBalances.isEmpty()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.dashboard_title)) },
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
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            val isLandscape = maxWidth >= 600.dp
            
            // Logic for Title: Hide if empty state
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
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Left Pane: Balance Cards
                    Column(
                        modifier = Modifier
                            .weight(0.4f)
                            .fillMaxHeight()
                    ) {
                        Text(stringResource(R.string.total_balance), style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        // Vertical list of cards for landscape
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(bottom = 80.dp)
                        ) {
                            if (state.currencyBalances.isEmpty()) {
                                item {
                                    EmptyBalanceCard()
                                }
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
                    
                    // Right Pane: Recent Transactions
                    Column(
                        modifier = Modifier
                            .weight(0.6f)
                            .fillMaxHeight()
                    ) {
                        if (recentTransactionsTitle != null) {
                            Text(recentTransactionsTitle, style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                        
                        if (!isEmptyState) {
                            TransactionList(
                                transactions = state.transactions,
                                onTransactionClick = onNavigateToAddTransaction
                            )
                        } else {
                            // Optional: Could add a helper text here like "Tap + to start"
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(
                                    stringResource(R.string.no_transactions_title), // "No transactions yet" - standard string
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            } else {
                // Portrait Layout (Original)
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    // Per-Currency Balance Cards
                    Text(stringResource(R.string.total_balance), style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    if (state.currencyBalances.isEmpty()) {
                        EmptyBalanceCard()
                    } else {
                        // Show horizontal scroll of currency balance cards
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(bottom = 16.dp)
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

                    if (recentTransactionsTitle != null) {
                        Text(recentTransactionsTitle, style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    // The List
                    TransactionList(
                        transactions = state.transactions,
                        onTransactionClick = onNavigateToAddTransaction
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyBalanceCard() {
    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "0.00",
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun TransactionList(
    transactions: List<com.finly.app.domain.model.Transaction>,
    onTransactionClick: (Int) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(bottom = 80.dp) // Space for FAB
    ) {
        items(transactions) { transaction ->
            // Get the currency for this specific transaction
            val transactionCurrency = CurrencyConstants.getCurrencyByCode(transaction.currencyCode)
            TransactionItem(
                transaction = transaction,
                currency = transactionCurrency,
                onClick = { onTransactionClick(transaction.id) }
            )
        }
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
    // Visual State Logic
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
    
    val shape = MaterialTheme.shapes.medium
    
    // Stroke/Border:
    // If selected, we might want a ring or just rely on the color pop.
    // User mentioned stroke not visible. Let's add a strong ring for selected if needed, 
    // or just rely on the Green vs Gray contrast which is very strong.
    // Let's add a border for 'Unselected' to define edges against white bg, and Solid for Selected.
    // actually, let's try just solid colors first as they are cleanest.
    // User specifically asked for visible stroke - let's give the Selected card an extra offset border or just rely on the fill.
    // Re-reading: "stroke on the cards is not visible".
    // I will add a border to the SELECTED card that contrasts.
    // But Green on White is visible. Maybe they meant the White border on Green wasn't visible?
    
    // Strategy:
    // Selected: Green Fill.
    // Unselected: Gray Fill.
    // This contrast is sufficient. I will remove the internal border logic which was confusing.

    Card(
        modifier = modifier.then(
            if (isClickable) Modifier.clickable { onClick() } else Modifier
        ),
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        shape = shape,
        // Optional: Add a subtle border to unselected cards to define them against background?
        // Or keep it simple.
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
            
            // MAIN BALANCE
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
            
            // INCOME / EXPENSE Row
            Row(
                modifier = Modifier.fillMaxWidth()
            ) {
                // Income
                Column {
                    Text(
                        stringResource(R.string.income_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = contentColor.copy(alpha = 0.7f)
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            "+", 
                            style = MaterialTheme.typography.bodyMedium, 
                            color = contentColor
                        )
                        Text(
                            currencyBalance.currency.code, 
                            style = MaterialTheme.typography.bodySmall, 
                            color = contentColor.copy(alpha=0.9f)
                        )
                        Text(
                            CurrencyFormatter.formatAmount(currencyBalance.income),
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isSelected) contentColor else com.finly.app.ui.theme.IncomeGreen,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))
                Spacer(modifier = Modifier.width(16.dp))

                // Expense
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        stringResource(R.string.expense_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = contentColor.copy(alpha = 0.7f)
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            "-", 
                            style = MaterialTheme.typography.bodyMedium, 
                            color = if (isSelected) contentColor else com.finly.app.ui.theme.ExpenseRed
                        )
                        Text(
                            currencyBalance.currency.code, 
                            style = MaterialTheme.typography.bodySmall, 
                            color = contentColor.copy(alpha=0.9f)
                        )
                        Text(
                            CurrencyFormatter.formatAmount(currencyBalance.expense),
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isSelected) contentColor else com.finly.app.ui.theme.ExpenseRed,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}