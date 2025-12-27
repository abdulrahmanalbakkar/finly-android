package com.finly.app.presentation.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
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
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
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
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 600.dp) // Constrain width
                        .padding(paddingValues)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Unified Currency Settings Section
                    item {
                        Text(
                            text = stringResource(R.string.my_currencies),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    items(state.allCurrencies.filter {
                        state.userPreferences.favoriteCurrencyCodes.contains(
                            it.code
                        )
                    }) { currency ->
                        val isDefault = currency.code == state.userPreferences.defaultCurrencyCode

                        ListItem(
                            headlineContent = {
                                Text(
                                    "${currency.symbol} - ${
                                        currency.nameResId?.let {
                                            stringResource(
                                                it
                                            )
                                        } ?: currency.getDisplayName()
                                    }")
                            },
                            supportingContent = { Text(currency.code) },
                            leadingContent = {
                                RadioButton(
                                    selected = isDefault,
                                    onClick = { viewModel.setDefaultCurrency(currency.code) }
                                )
                            },
                            trailingContent = {
                                IconButton(
                                    onClick = { viewModel.toggleFavoriteCurrency(currency.code) },
                                    enabled = !isDefault
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = stringResource(R.string.delete),
                                        tint = if (isDefault) MaterialTheme.colorScheme.onSurface.copy(
                                            alpha = 0.38f
                                        ) else MaterialTheme.colorScheme.error
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.setDefaultCurrency(currency.code) }
                        )
                        Divider()
                    }

                    item {
                        Button(
                            onClick = {
                                isMultiSelect = true
                                showCurrencySheet = true
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.add_currency))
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
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                val languages = listOf(
                                    "system" to stringResource(R.string.system_default),
                                    "en" to "English",
                                    "tr" to "Türkçe",
                                    "ar" to "العربية"
                                )

                                languages.forEach { (code, name) ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .selectable(
                                                selected = state.userPreferences.languageCode == code,
                                                onClick = { viewModel.setLanguage(code) },
                                                role = Role.RadioButton
                                            )
                                            .padding(vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = state.userPreferences.languageCode == code,
                                            onClick = null // Handled by Row selectable
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = name,
                                            style = MaterialTheme.typography.bodyLarge
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Theme Settings Section
                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = stringResource(R.string.theme_settings),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                val themes = listOf(
                                    "system" to stringResource(R.string.system_default),
                                    "light" to stringResource(R.string.theme_light),
                                    "dark" to stringResource(R.string.theme_dark)
                                )

                                themes.forEach { (code, name) ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .selectable(
                                                selected = state.userPreferences.theme == code,
                                                onClick = { viewModel.setTheme(code) },
                                                role = Role.RadioButton
                                            )
                                            .padding(vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = state.userPreferences.theme == code,
                                            onClick = null // Handled by Row selectable
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = name,
                                            style = MaterialTheme.typography.bodyLarge
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
