package com.finly.app.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finly.app.common.CurrencyFormatter
import com.finly.app.common.MyDateUtils
import com.finly.app.common.getLocalizedCategoryName
import com.finly.app.domain.model.Transaction
import com.finly.app.domain.model.TransactionType
import com.finly.app.ui.theme.TransactionExpenseColor
import com.finly.app.ui.theme.TransactionIncomeColor

/**
 * Shared transaction card composable used across HomeScreen and DeletedItemsScreen.
 * 
 * Displays transaction details including title, category, date, and formatted amount.
 * 
 * @param transaction The transaction data to display
 * @param onClick Optional click handler. If null, the card is not clickable.
 * @param modifier Modifier for the card
 */
@Composable
fun TransactionCard(
    modifier: Modifier = Modifier,
    transaction: Transaction,
    onClick: (() -> Unit)? = null
) {
    val cardModifier = modifier
        .fillMaxWidth()
        .padding(vertical = 4.dp)

    val cardColors = CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.surfaceVariant
    )

    val cardShape = RoundedCornerShape(8.dp)
    val cardElevation = CardDefaults.cardElevation(defaultElevation = 2.dp)

    if (onClick != null) {
        Card(
            modifier = cardModifier,
            shape = cardShape,
            elevation = cardElevation,
            colors = cardColors,
            onClick = onClick
        ) {
            TransactionCardContent(transaction = transaction)
        }
    } else {
        Card(
            modifier = cardModifier,
            shape = cardShape,
            elevation = cardElevation,
            colors = cardColors
        ) {
            TransactionCardContent(transaction = transaction)
        }
    }
}

@Composable
private fun TransactionCardContent(transaction: Transaction) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp, 12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = getLocalizedCategoryName(transaction.category),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
            Text(
                text = transaction.title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        val valueColor = if (transaction.type == TransactionType.INCOME) {
            TransactionIncomeColor
        } else {
            TransactionExpenseColor
        }

        val isIncome = transaction.type == TransactionType.INCOME
        val formattedValue = (if (isIncome) "+" else "-") + CurrencyFormatter.formatAmount(transaction.amount)

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = MyDateUtils.formatDatePickerDate(transaction.date),
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = formattedValue,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = valueColor
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = transaction.currencyCode,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = valueColor
                )
            }
        }
    }
}
