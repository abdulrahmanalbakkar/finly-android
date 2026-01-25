package com.finly.app.presentation.home.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.finly.app.R
import com.finly.app.common.CurrencyFormatter
import com.finly.app.presentation.home.CurrencyBalance
import com.finly.app.ui.theme.TransactionExpenseColor
import com.finly.app.ui.theme.TransactionIncomeColor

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

@Composable
fun CurrencyBalanceCard(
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
                            color = if (isSelected) contentColor else TransactionIncomeColor,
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
                            color = if (isSelected) contentColor else TransactionExpenseColor,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}
