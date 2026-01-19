package com.finly.app.presentation.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.finly.app.R
import com.finly.app.common.MyDateUtils
import com.finly.app.common.PeriodUtils
import com.finly.app.domain.model.PeriodSelection

/**
 * Bottom sheet for selecting the viewing period for transactions.
 *
 * @param currentSelection The currently selected period.
 * @param periodBoundaries Current period's start and end timestamps.
 * @param previousPeriodBoundaries Previous period's start and end timestamps.
 * @param onSelect Callback when a period is selected.
 * @param onDismiss Callback to dismiss the sheet.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeriodSelectorSheet(
    currentSelection: PeriodSelection,
    periodBoundaries: Pair<Long, Long>?,
    previousPeriodBoundaries: Pair<Long, Long>?,
    onSelect: (PeriodSelection) -> Unit,
    onDismiss: () -> Unit,
    onNavigateToSettings: () -> Unit = {}
) {
    var showDateRangePicker by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 32.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 4.dp, top = 12.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.select_period),
                style = MaterialTheme.typography.titleLarge
            )
            IconButton(onClick = {
                onDismiss()
                onNavigateToSettings()
            }) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = stringResource(R.string.settings_title),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Current Period option
        PeriodOptionItem(
            title = stringResource(R.string.current_period),
            subtitle = periodBoundaries?.let { PeriodUtils.formatPeriodRange(it.first, it.second) },
            isSelected = currentSelection is PeriodSelection.CurrentPeriod,
            onClick = {
                onSelect(PeriodSelection.CurrentPeriod)
                onDismiss()
            }
        )

        // Previous Period option
        PeriodOptionItem(
            title = stringResource(R.string.previous_period),
            subtitle = previousPeriodBoundaries?.let { PeriodUtils.formatPeriodRange(it.first, it.second) },
            isSelected = currentSelection is PeriodSelection.PreviousPeriod,
            onClick = {
                onSelect(PeriodSelection.PreviousPeriod)
                onDismiss()
            }
        )

        // All Time option
        PeriodOptionItem(
            title = stringResource(R.string.all_time),
            subtitle = null,
            isSelected = currentSelection is PeriodSelection.AllTime,
            onClick = {
                onSelect(PeriodSelection.AllTime)
                onDismiss()
            }
        )

        // Custom Range option
        PeriodOptionItem(
            title = stringResource(R.string.custom_range),
            subtitle = if (currentSelection is PeriodSelection.CustomRange) {
                PeriodUtils.formatPeriodRange(currentSelection.start, currentSelection.end)
            } else null,
            isSelected = currentSelection is PeriodSelection.CustomRange,
            onClick = { showDateRangePicker = true }
        )
    }

    // Date range picker dialog
    if (showDateRangePicker) {
        val initialStart = if (currentSelection is PeriodSelection.CustomRange) currentSelection.start else null
        val initialEnd = if (currentSelection is PeriodSelection.CustomRange) currentSelection.end else null
        
        val dateRangePickerState = rememberDateRangePickerState(
            initialSelectedStartDateMillis = initialStart,
            initialSelectedEndDateMillis = initialEnd
        )

        DatePickerDialog(
            onDismissRequest = { showDateRangePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val start = dateRangePickerState.selectedStartDateMillis
                        val end = dateRangePickerState.selectedEndDateMillis
                        if (start != null && end != null) {
                            onSelect(PeriodSelection.CustomRange(start, end))
                            onDismiss()
                        }
                        showDateRangePicker = false
                    },
                    enabled = dateRangePickerState.selectedStartDateMillis != null && 
                              dateRangePickerState.selectedEndDateMillis != null
                ) {
                    Text(stringResource(android.R.string.ok))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDateRangePicker = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 500.dp)
            ) {
                DateRangePicker(
                    state = dateRangePickerState,
                    title = {
                        Text(
                            text = stringResource(R.string.custom_range),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 16.dp)
                        )
                    },
                    headline = {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    stringResource(R.string.date_from),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    dateRangePickerState.selectedStartDateMillis?.let {
                                        MyDateUtils.formatDatePickerDate(it)
                                    } ?: "—",
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    stringResource(R.string.date_to),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    dateRangePickerState.selectedEndDateMillis?.let {
                                        MyDateUtils.formatDatePickerDate(it)
                                    } ?: "—",
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                        }
                    },
                    showModeToggle = false,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun PeriodOptionItem(
    title: String,
    subtitle: String?,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    ListItem(
        headlineContent = {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
        },
        supportingContent = subtitle?.let {
            {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        trailingContent = if (isSelected) {
            {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        } else null,
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        modifier = Modifier.clickable(onClick = onClick)
    )
}
