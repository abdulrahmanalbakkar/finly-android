package com.finly.app.presentation.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.InputChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.finly.app.R
import com.finly.app.common.getLocalizedCategoryName
import com.finly.app.domain.model.TransactionType
import com.finly.app.presentation.home.TransactionFilterState

@Composable
internal fun getLocalizedTransactionType(type: TransactionType): String {
    return when (type) {
        TransactionType.INCOME -> stringResource(R.string.income_label)
        TransactionType.EXPENSE -> stringResource(R.string.expense_label)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveFilterChips(
    filterState: TransactionFilterState,
    onRemoveType: (TransactionType) -> Unit,
    onRemoveCategory: (String) -> Unit,
    onClearAmountRange: () -> Unit = {},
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

        // Amount range chip
        val (min, max) = filterState.amountRange
        if (min != null || max != null) {
            item {
                val minFormatted = min?.let { formatAmount(it) }
                val maxFormatted = max?.let { formatAmount(it) }
                InputChip(
                    selected = true,
                    onClick = { onClearAmountRange() },
                    label = {
                        Text(
                            when {
                                minFormatted != null && maxFormatted != null -> "$minFormatted - $maxFormatted"
                                minFormatted != null -> "≥ $minFormatted"
                                maxFormatted != null -> "≤ $maxFormatted"
                                else -> ""
                            }
                        )
                    },
                    trailingIcon = { Icon(Icons.Default.Close, null, Modifier.size(16.dp)) }
                )
            }
        }
    }
}

/**
 * Format amount without trailing .0 for whole numbers.
 */
private fun formatAmount(value: Double): String {
    return if (value == value.toLong().toDouble()) {
        value.toLong().toString()
    } else {
        value.toString()
    }
}
