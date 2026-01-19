package com.finly.app.presentation.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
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
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TransactionCard(
    modifier: Modifier = Modifier,
    transaction: Transaction,
    isSelected: Boolean = false,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null
) {
    val haptics = LocalHapticFeedback.current

    // Define colors based on selection state
    val containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
    val contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant

    val cardModifier = modifier
        .fillMaxWidth()
        .padding(vertical = 4.dp)
        .let { mod ->
            if (onClick != null || onLongClick != null) {
                mod.combinedClickable(
                    onClick = { onClick?.invoke() },
                    onLongClick = {
                        if (onLongClick != null) {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onLongClick()
                        }
                    }
                )
            } else {
                mod
            }
        }

    Card(
        modifier = cardModifier,
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 8.dp else 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = contentColor
        )
    ) {
        TransactionCardContent(transaction = transaction, isSelected = isSelected)
    }
}

@Composable
private fun TransactionCardContent(
    transaction: Transaction,
    isSelected: Boolean
) {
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
                color = if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f) 
                       else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
            Text(
                text = transaction.title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) MaterialTheme.colorScheme.onPrimary 
                       else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        val valueColor = if (isSelected) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            if (transaction.type == TransactionType.INCOME) {
                TransactionIncomeColor
            } else {
                TransactionExpenseColor
            }
        }

        val isIncome = transaction.type == TransactionType.INCOME
        val formattedValue = (if (isIncome) "+" else "-") + CurrencyFormatter.formatAmount(transaction.amount)

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = MyDateUtils.formatDatePickerDate(transaction.date),
                fontSize = 13.sp,
                color = if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                       else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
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
