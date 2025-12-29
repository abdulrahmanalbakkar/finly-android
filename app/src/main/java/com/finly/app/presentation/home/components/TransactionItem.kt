package com.finly.app.presentation.home.components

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finly.app.common.CurrencyFormatter
import com.finly.app.common.DateUtils
import com.finly.app.common.getLocalizedCategoryName
import com.finly.app.domain.model.Currency
import com.finly.app.domain.model.Transaction
import com.finly.app.domain.model.TransactionType
import com.finly.app.ui.theme.TransactionExpenseColor
import com.finly.app.ui.theme.TransactionIncomeColor

@Composable
fun TransactionItem(
    transaction: Transaction,
    currency: Currency?,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        onClick = onClick // Make card clickable
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = transaction.title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = getLocalizedCategoryName(transaction.category),
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = DateUtils.formatDatePickerDate(transaction.date),
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }

            // Amount Logic: Green for Income, Red for Expense
            val amountColor = if (transaction.type == TransactionType.INCOME) {
                TransactionIncomeColor
            } else {
                TransactionExpenseColor
            }

            val isIncome = transaction.type == TransactionType.INCOME
            val formattedAmount = currency?.let {
                CurrencyFormatter.format(
                    amount = transaction.amount,
                    currency = it,
                    showSign = true,
                    isIncome = isIncome
                )
            } ?: "${if (isIncome) "+" else "-"}${transaction.amount}"

            Text(
                text = formattedAmount,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = amountColor
            )

            Spacer(modifier = Modifier.width(8.dp))


        }
    }
}