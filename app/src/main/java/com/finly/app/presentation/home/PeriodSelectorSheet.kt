package com.finly.app.presentation.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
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
import com.finly.app.domain.model.PeriodType
import com.finly.app.domain.model.UserPreferences
import com.finly.app.presentation.settings.components.PayPeriodCard

/**
 * Bottom sheet for selecting the viewing period for transactions.
 *
 * @param currentSelection The currently selected period.
 * @param periodType The user's configured period type (for calculating boundaries).
 * @param periodStartDayOfMonth For MONTHLY periods.
 * @param periodStartDayOfWeek For WEEKLY periods.
 * @param periodLength For CUSTOM periods.
 * @param periodAnchorDate For CUSTOM periods.
 * @param onSelect Callback when a period is selected.
 * @param onNavigatePrevious Callback to navigate to previous period.
 * @param onNavigateNext Callback to navigate to next period.
 * @param onDismiss Callback to dismiss the sheet.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeriodSelectorSheet(
    currentSelection: PeriodSelection,
    periodType: PeriodType,
    periodStartDayOfMonth: Int,
    periodStartDayOfWeek: Int,
    periodLength: Int,
    periodAnchorDate: Long?,
    onSelect: (PeriodSelection) -> Unit,
    onNavigatePrevious: () -> Unit,
    onNavigateNext: () -> Unit,
    onDismiss: () -> Unit,
    onSetPeriodType: (String) -> Unit = {},
    onSetPeriodStartDayOfWeek: (Int) -> Unit = {},
    onSetPeriodStartDayOfMonth: (Int) -> Unit = {},
    onSetPeriodAnchorDate: (Long) -> Unit = {},
    onSetPeriodLength: (Int) -> Unit = {}
) {
    var showDateRangePicker by rememberSaveable { mutableStateOf(false) }
    var showPeriodSettings by rememberSaveable { mutableStateOf(false) }

    AnimatedContent(
        targetState = showPeriodSettings,
        transitionSpec = {
            fadeIn(animationSpec = tween(300)) togetherWith fadeOut(animationSpec = tween(300))
        },
        label = "PeriodSheetContent"
    ) { isShowingSettings ->
        if (isShowingSettings) {
            // Period Settings View
            PeriodSettingsContent(
                periodType = periodType,
                periodStartDayOfMonth = periodStartDayOfMonth,
                periodStartDayOfWeek = periodStartDayOfWeek,
                periodLength = periodLength,
                periodAnchorDate = periodAnchorDate,
                onSetPeriodType = onSetPeriodType,
                onSetPeriodStartDayOfWeek = onSetPeriodStartDayOfWeek,
                onSetPeriodStartDayOfMonth = onSetPeriodStartDayOfMonth,
                onSetPeriodAnchorDate = onSetPeriodAnchorDate,
                onSetPeriodLength = onSetPeriodLength,
                onBack = { showPeriodSettings = false }
            )
        } else {
            // Period Selector View
            PeriodSelectorContent(
                currentSelection = currentSelection,
                periodType = periodType,
                periodStartDayOfMonth = periodStartDayOfMonth,
                periodStartDayOfWeek = periodStartDayOfWeek,
                periodLength = periodLength,
                periodAnchorDate = periodAnchorDate,
                onSelect = onSelect,
                onNavigatePrevious = onNavigatePrevious,
                onNavigateNext = onNavigateNext,
                onSettingsClick = { showPeriodSettings = true },
                onCustomRangeClick = { showDateRangePicker = true }
            )
        }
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
private fun PeriodSelectorContent(
    currentSelection: PeriodSelection,
    periodType: PeriodType,
    periodStartDayOfMonth: Int,
    periodStartDayOfWeek: Int,
    periodLength: Int,
    periodAnchorDate: Long?,
    onSelect: (PeriodSelection) -> Unit,
    onNavigatePrevious: () -> Unit,
    onNavigateNext: () -> Unit,
    onSettingsClick: () -> Unit,
    onCustomRangeClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 32.dp)
    ) {
        // Header
        Text(
            text = stringResource(R.string.select_period),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 16.dp)
        )

        // Option 1: Specific Period with navigation
        val displayedSelection = when (currentSelection) {
            is PeriodSelection.SpecificPeriod -> currentSelection
            else -> PeriodSelection.SpecificPeriod(0) // Show current period when on All Time/Custom
        }
        
        val boundaries = PeriodUtils.calculatePeriodBoundaries(
            periodType = periodType,
            periodStartDayOfMonth = periodStartDayOfMonth,
            periodStartDayOfWeek = periodStartDayOfWeek,
            periodLength = periodLength,
            periodAnchorDate = periodAnchorDate,
            offset = displayedSelection.offset
        )
        
        val periodLabel = PeriodUtils.getPeriodLabel(periodType, boundaries.first, boundaries.second)
        val dateRangeLabel = PeriodUtils.formatPeriodRange(boundaries.first, boundaries.second)

        // Specific Period Option
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    if (currentSelection !is PeriodSelection.SpecificPeriod) {
                        onSelect(PeriodSelection.SpecificPeriod(0))
                    }
                }
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Radio button
                androidx.compose.material3.RadioButton(
                    selected = currentSelection is PeriodSelection.SpecificPeriod,
                    onClick = {
                        if (currentSelection !is PeriodSelection.SpecificPeriod) {
                            onSelect(PeriodSelection.SpecificPeriod(0))
                        }
                    }
                )
                
                // Left arrow
                IconButton(
                    onClick = {
                        if (currentSelection is PeriodSelection.SpecificPeriod) {
                            onNavigatePrevious()
                        } else {
                            onSelect(PeriodSelection.SpecificPeriod(-1))
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.navigate_previous_period),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                // Period name and date
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            // Jump to current period
                            if (currentSelection is PeriodSelection.SpecificPeriod && displayedSelection.offset != 0) {
                                onSelect(PeriodSelection.SpecificPeriod(0))
                            }
                        }
                ) {
                    Text(
                        text = periodLabel,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (currentSelection is PeriodSelection.SpecificPeriod)
                            MaterialTheme.colorScheme.onSurface
                        else
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = dateRangeLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Right arrow
                IconButton(
                    onClick = {
                        if (currentSelection is PeriodSelection.SpecificPeriod) {
                            onNavigateNext()
                        } else {
                            onSelect(PeriodSelection.SpecificPeriod(1))
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = stringResource(R.string.navigate_next_period),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                // Settings gear
                IconButton(onClick = onSettingsClick) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = stringResource(R.string.settings_title),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // All Time option
        ListItem(
            headlineContent = {
                Text(
                    text = stringResource(R.string.all_time),
                    style = MaterialTheme.typography.bodyLarge
                )
            },
            leadingContent = {
                androidx.compose.material3.RadioButton(
                    selected = currentSelection is PeriodSelection.AllTime,
                    onClick = {
                        onSelect(PeriodSelection.AllTime)
                    }
                )
            },
            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
            modifier = Modifier.clickable {
                onSelect(PeriodSelection.AllTime)
            }
        )

        // Custom Range option
        ListItem(
            headlineContent = {
                Text(
                    text = stringResource(R.string.custom_range),
                    style = MaterialTheme.typography.bodyLarge
                )
            },
            supportingContent = if (currentSelection is PeriodSelection.CustomRange) {
                {
                    Text(
                        text = PeriodUtils.formatPeriodRange(currentSelection.start, currentSelection.end),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else null,
            leadingContent = {
                androidx.compose.material3.RadioButton(
                    selected = currentSelection is PeriodSelection.CustomRange,
                    onClick = onCustomRangeClick
                )
            },
            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
            modifier = Modifier.clickable { onCustomRangeClick() }
        )
    }
}

@Composable
private fun PeriodSettingsContent(
    periodType: PeriodType,
    periodStartDayOfMonth: Int,
    periodStartDayOfWeek: Int,
    periodLength: Int,
    periodAnchorDate: Long?,
    onSetPeriodType: (String) -> Unit,
    onSetPeriodStartDayOfWeek: (Int) -> Unit,
    onSetPeriodStartDayOfMonth: (Int) -> Unit,
    onSetPeriodAnchorDate: (Long) -> Unit,
    onSetPeriodLength: (Int) -> Unit,
    onBack: () -> Unit
) {
    val userPreferences = UserPreferences(
        periodType = when (periodType) {
            PeriodType.WEEKLY -> "weekly"
            PeriodType.CUSTOM -> "custom"
            else -> "monthly"
        },
        periodStartDayOfMonth = periodStartDayOfMonth,
        periodStartDayOfWeek = periodStartDayOfWeek,
        periodLength = periodLength,
        periodAnchorDate = periodAnchorDate
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 32.dp)
    ) {
        // Header with back button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 8.dp, end = 24.dp, top = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            var showPayPeriodHelp by rememberSaveable { mutableStateOf(false) }

            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.back),
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = stringResource(R.string.pay_period_title),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(start = 8.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = stringResource(R.string.pay_period_help_title),
                modifier = Modifier
                    .size(18.dp)
                    .clickable { showPayPeriodHelp = true },
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (showPayPeriodHelp) {
                AlertDialog(
                    onDismissRequest = { showPayPeriodHelp = false },
                    confirmButton = {
                        TextButton(onClick = { showPayPeriodHelp = false }) {
                            Text(stringResource(android.R.string.ok))
                        }
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.DateRange,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    title = { Text(stringResource(R.string.pay_period_help_title)) },
                    text = { Text(stringResource(R.string.pay_period_help_text)) }
                )
            }
        }

        // PayPeriodCard content
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .verticalScroll(rememberScrollState())
        ) {
            PayPeriodCard(
                userPreferences = userPreferences,
                onSetPeriodType = onSetPeriodType,
                onSetPeriodStartDayOfWeek = onSetPeriodStartDayOfWeek,
                onSetPeriodStartDayOfMonth = onSetPeriodStartDayOfMonth,
                onSetPeriodAnchorDate = onSetPeriodAnchorDate,
                onSetPeriodLength = onSetPeriodLength,
                onHelpClick = {}
            )
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}
