package com.finly.app.presentation.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.finly.app.R
import com.finly.app.domain.model.Currency

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateUp: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    var showCurrencySheet by remember { mutableStateOf(false) }
    var isMultiSelect by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()
    val scope = rememberCoroutineScope()

    if (showCurrencySheet) {
        ModalBottomSheet(
            onDismissRequest = { showCurrencySheet = false },
            sheetState = sheetState
        ) {
            CurrencySelectionSheet(
                allCurrencies = state.allCurrencies,
                selectedCurrencyCodes = if (isMultiSelect) {
                    state.userPreferences.favoriteCurrencyCodes
                } else {
                    setOf(state.userPreferences.defaultCurrencyCode)
                },
                onCurrencySelected = { currency ->
                    if (isMultiSelect) {
                        viewModel.toggleFavoriteCurrency(currency.code)
                    } else {
                        viewModel.setDefaultCurrency(currency.code)
                        showCurrencySheet = false
                    }
                },
                multiSelect = isMultiSelect,
                onDismissRequest = { showCurrencySheet = false }
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_title)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateUp) {
                        Icon(Icons.Default.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                }
            )
        }
    ) { paddingValues ->
        if (state.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Currency Settings Section
                item {
                    Text(
                        text = stringResource(R.string.currency_settings),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Default Currency Section
                item {
                    Text(
                        text = stringResource(R.string.default_currency),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                isMultiSelect = false
                                showCurrencySheet = true
                            },
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            state.selectedCurrency?.let { currency ->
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
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                // Favorite Currencies Section
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.favorite_currencies),
                            style = MaterialTheme.typography.titleMedium
                        )
                        TextButton(
                            onClick = {
                                isMultiSelect = true
                                showCurrencySheet = true
                            }
                        ) {
                            Text(stringResource(R.string.manage))
                        }
                    }
                }

                item {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        state.allCurrencies
                            .filter { state.userPreferences.favoriteCurrencyCodes.contains(it.code) }
                            .forEach { currency ->
                                FilterChip(
                                    selected = true,
                                    onClick = { viewModel.toggleFavoriteCurrency(currency.code) },
                                    label = { Text("${currency.symbol} ${currency.code}") },
                                    leadingIcon = { Icon(Icons.Default.Check, contentDescription = null, Modifier.size(18.dp)) }
                                )
                            }
                        
                        if (state.userPreferences.favoriteCurrencyCodes.isEmpty()) {
                            Text(
                                text = "No favorite currencies selected",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }
                }

                // Language Settings Section
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = stringResource(R.string.language_settings),
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Text(
                            text = stringResource(R.string.language_hint),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(16.dp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
