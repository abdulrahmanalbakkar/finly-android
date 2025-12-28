package com.finly.app.presentation.home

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
            FloatingActionButton(
                onClick = { onNavigateToAddTransaction(null) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.add_transaction))
            }
        }
    ) { paddingValues ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            val isLandscape = maxWidth >= 600.dp
            
            val recentTransactionsTitle = if (state.selectedCurrencyFilter != null) {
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
                        Text(recentTransactionsTitle, style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        TransactionList(
                            transactions = state.transactions,
                            onTransactionClick = onNavigateToAddTransaction
                        )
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

                    Text(recentTransactionsTitle, style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))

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
    val borderColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent
    val containerColor = if (isClickable && !isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.7f) else MaterialTheme.colorScheme.primary
    val borderWidth = if (isSelected) 3.dp else 0.dp
    
    // We add an extra border indicator for better visibility
    val shape = MaterialTheme.shapes.medium

    Card(
        modifier = modifier.then(
            if (isClickable) Modifier.clickable { onClick() } else Modifier
        ),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        shape = shape,
        border = if (isSelected) androidx.compose.foundation.BorderStroke(borderWidth, MaterialTheme.colorScheme.onPrimary) else null
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            
            Text(
                "${currencyBalance.currency.symbol} - ${currencyBalance.currency.getDisplayName()}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            // MAIN BALANCE: Row { Text(Code), Text(Amount) }
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = currencyBalance.currency.code,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f),
                    modifier = Modifier.padding(bottom = 4.dp) // Align baseline-ish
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
                    color = MaterialTheme.colorScheme.onPrimary,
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
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f)
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            "+", 
                            style = MaterialTheme.typography.bodyMedium, 
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Text(
                            currencyBalance.currency.code, 
                            style = MaterialTheme.typography.bodySmall, 
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha=0.9f)
                        )
                        Text(
                            CurrencyFormatter.formatAmount(currencyBalance.income),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimary,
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
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f)
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            "-", 
                            style = MaterialTheme.typography.bodyMedium, 
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Text(
                            currencyBalance.currency.code, 
                            style = MaterialTheme.typography.bodySmall, 
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha=0.9f)
                        )
                        Text(
                            CurrencyFormatter.formatAmount(currencyBalance.expense),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}