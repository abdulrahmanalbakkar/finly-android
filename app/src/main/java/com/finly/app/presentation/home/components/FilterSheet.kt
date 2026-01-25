package com.finly.app.presentation.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.finly.app.R
import com.finly.app.common.getLocalizedCategoryName
import com.finly.app.domain.model.TransactionType
import com.finly.app.presentation.home.TransactionFilterState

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
