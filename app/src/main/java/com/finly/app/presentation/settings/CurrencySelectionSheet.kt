package com.finly.app.presentation.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.finly.app.R
import com.finly.app.common.clearFocusOnTap
import com.finly.app.domain.model.Currency

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrencySelectionSheet(
    allCurrencies: List<Currency>,
    selectedCurrencyCodes: Set<String>,
    onCurrencySelected: (Currency) -> Unit,
    multiSelect: Boolean,
    onDismissRequest: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }

    // We only want to re-sort when search query changes or ALL currencies change.
    // We explicitly exclude 'selectedCurrencyCodes' from remember keys so that
    // the list doesn't re-shuffle *while* the user is clicking items.
    // The sorting will update next time the sheet is opened (recomposed from scratch).
    val filteredCurrencies = remember(allCurrencies, searchQuery) {
        val list = if (searchQuery.isBlank()) {
            allCurrencies
        } else {
            allCurrencies.filter {
                it.code.contains(searchQuery, ignoreCase = true) ||
                it.getDisplayName().contains(searchQuery, ignoreCase = true)
            }
        }

        list.sortedWith(
            compareByDescending<Currency> { selectedCurrencyCodes.contains(it.code) }
                .thenBy { it.code }
        )
    }

    val focusManager = LocalFocusManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .clearFocusOnTap(focusManager)
            .padding(16.dp)
    ) {
        // Header with Close Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.select_currency),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onDismissRequest) {
                Icon(Icons.Default.Close, contentDescription = stringResource(R.string.back))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(stringResource(R.string.search_currency_hint)) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        // List of Currencies
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filteredCurrencies, key = { it.code }) { currency ->
                val isSelected = selectedCurrencyCodes.contains(currency.code)

                CurrencyItem(
                    currency = currency,
                    isSelected = isSelected,
                    showCheckbox = multiSelect,
                    onClick = { onCurrencySelected(currency) }
                )
                Divider(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            }
        }
    }
}

@Composable
private fun CurrencyItem(
    currency: Currency,
    isSelected: Boolean,
    showCheckbox: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "${currency.symbol} - ${currency.nameResId?.let { stringResource(it) } ?: currency.getDisplayName()}",
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = currency.code,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (showCheckbox) {
            Checkbox(
                checked = isSelected,
                onCheckedChange = { onClick() }
            )
        } else if (isSelected) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}
