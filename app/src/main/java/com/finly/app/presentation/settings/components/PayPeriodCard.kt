package com.finly.app.presentation.settings.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.finly.app.R
import com.finly.app.common.MyDateUtils
import com.finly.app.common.PeriodUtils
import com.finly.app.domain.model.PeriodType
import com.finly.app.domain.model.UserPreferences
import com.finly.app.presentation.settings.PeriodLengthPickerDialog
import com.finly.app.presentation.components.MyDatePickerDialog

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PayPeriodCard(
    userPreferences: UserPreferences,
    onSetPeriodType: (String) -> Unit,
    onSetPeriodStartDayOfWeek: (Int) -> Unit,
    onSetPeriodStartDayOfMonth: (Int) -> Unit,
    onSetPeriodAnchorDate: (Long) -> Unit,
    onSetPeriodLength: (Int) -> Unit,
    onHelpClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Period Type Selection
            Text(
                text = stringResource(R.string.period_type),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))

            val periodTypes = listOf(
                "weekly" to stringResource(R.string.period_type_weekly),
                "monthly" to stringResource(R.string.period_type_monthly),
                "custom" to stringResource(R.string.period_type_custom)
            )

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                periodTypes.forEach { (code, name) ->
                    FilterChip(
                        selected = userPreferences.periodType == code,
                        onClick = { onSetPeriodType(code) },
                        label = {
                            Text(
                                text = name,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
            Spacer(modifier = Modifier.height(12.dp))

            // Start Day Selection (varies by period type)
            if (userPreferences.periodType != "custom") {
                Text(
                    text = stringResource(R.string.period_start_day),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            when (userPreferences.periodType) {
                "weekly" -> {
                    var showDayPicker by rememberSaveable { mutableStateOf(false) }
                    val daysOfWeek = listOf(
                        1 to R.string.day_monday,
                        2 to R.string.day_tuesday,
                        3 to R.string.day_wednesday,
                        4 to R.string.day_thursday,
                        5 to R.string.day_friday,
                        6 to R.string.day_saturday,
                        7 to R.string.day_sunday
                    )

                    OutlinedCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showDayPicker = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val currentDayRes = daysOfWeek.find { it.first == userPreferences.periodStartDayOfWeek }?.second
                            Text(
                                text = currentDayRes?.let { stringResource(it) } ?: "",
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }

                    if (showDayPicker) {
                        var tempSelectedDay by remember { mutableStateOf(userPreferences.periodStartDayOfWeek) }
                        androidx.compose.ui.window.Dialog(
                            onDismissRequest = { showDayPicker = false }
                        ) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = stringResource(R.string.select_start_day),
                                        style = MaterialTheme.typography.titleLarge,
                                        modifier = Modifier.padding(bottom = 16.dp)
                                    )
                                    Box(modifier = Modifier.weight(1f, fill = false)) {
                                        FlowRow(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .verticalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            daysOfWeek.forEach { (dayNum, dayStringRes) ->
                                                FilterChip(
                                                    selected = tempSelectedDay == dayNum,
                                                    onClick = {
                                                        tempSelectedDay = dayNum
                                                    },
                                                    label = {
                                                        Text(
                                                            text = stringResource(dayStringRes),
                                                            style = MaterialTheme.typography.labelMedium
                                                        )
                                                    },
                                                    colors = FilterChipDefaults.filterChipColors(
                                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                                    )
                                                )
                                            }
                                        }
                                    }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 16.dp),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        TextButton(onClick = { showDayPicker = false }) {
                                            Text(stringResource(R.string.cancel))
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        TextButton(onClick = {
                                            onSetPeriodStartDayOfWeek(tempSelectedDay)
                                            showDayPicker = false
                                        }) {
                                            Text(stringResource(R.string.save))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                "custom" -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // 1. Start Date Picker
                        var showDatePicker by rememberSaveable { mutableStateOf(false) }

                        // Current anchor date or today if null
                        val currentAnchor = userPreferences.periodAnchorDate ?: System.currentTimeMillis()
                        val dateString = MyDateUtils.formatDatePickerDate(currentAnchor)

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.period_start_date),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            OutlinedCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showDatePicker = true }
                            ) {
                                Text(
                                    text = dateString,
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }

                        if (showDatePicker) {
                            MyDatePickerDialog(
                                initialSelectedDateMillis = currentAnchor,
                                onConfirm = { selectedMillis ->
                                    onSetPeriodAnchorDate(selectedMillis)
                                },
                                onDismiss = { showDatePicker = false }
                            )
                        }

                        // 2. Amount of days input
                        var showLengthPicker by rememberSaveable { mutableStateOf(false) }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.period_length),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            OutlinedCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showLengthPicker = true },
                                colors = CardDefaults.outlinedCardColors()
                            ) {
                                Text(
                                    text = if (userPreferences.periodLength == 365)
                                        stringResource(R.string.period_length_yearly)
                                    else
                                        pluralStringResource(R.plurals.period_length_days, userPreferences.periodLength, userPreferences.periodLength),
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }

                        if (showLengthPicker) {
                            PeriodLengthPickerDialog(
                                currentLength = userPreferences.periodLength,
                                onDismiss = { showLengthPicker = false },
                                onConfirm = { newLength ->
                                    onSetPeriodLength(newLength)
                                    showLengthPicker = false
                                }
                            )
                        }
                    }
                }
                "monthly" -> {
                    var showDayPicker by rememberSaveable { mutableStateOf(false) }

                    OutlinedCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showDayPicker = true }
                    ) {
                        Text(
                            text = userPreferences.periodStartDayOfMonth.toString(),
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(16.dp)
                        )
                    }

                    if (showDayPicker) {
                        var tempSelectedDay by remember { mutableStateOf(userPreferences.periodStartDayOfMonth) }
                        androidx.compose.ui.window.Dialog(
                            onDismissRequest = { showDayPicker = false }
                        ) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = stringResource(R.string.select_start_day),
                                        style = MaterialTheme.typography.titleLarge,
                                        modifier = Modifier.padding(bottom = 16.dp)
                                    )
                                    Box(modifier = Modifier.weight(1f, fill = false)) {
                                        FlowRow(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .verticalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            (1..28).forEach { day ->
                                                val isSelected = tempSelectedDay == day
                                                Box(
                                                    modifier = Modifier
                                                        .size(40.dp)
                                                        .background(
                                                            color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                                            shape = CircleShape
                                                        )
                                                        .clickable {
                                                            tempSelectedDay = day
                                                        },
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = day.toString(),
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 16.dp),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        TextButton(onClick = { showDayPicker = false }) {
                                            Text(stringResource(R.string.cancel))
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        TextButton(onClick = {
                                            onSetPeriodStartDayOfMonth(tempSelectedDay)
                                            showDayPicker = false
                                        }) {
                                            Text(stringResource(R.string.save))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                // No additional UI for monthly (day selector managed above)
            }

            // Period Preview
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
            Spacer(modifier = Modifier.height(12.dp))

            val periodType = when (userPreferences.periodType) {
                "weekly" -> PeriodType.WEEKLY
                "custom" -> PeriodType.CUSTOM
                else -> PeriodType.MONTHLY
            }
            val currentPeriod = PeriodUtils.calculatePeriodBoundaries(
                periodType = periodType,
                periodStartDayOfMonth = userPreferences.periodStartDayOfMonth,
                periodStartDayOfWeek = userPreferences.periodStartDayOfWeek,
                periodLength = userPreferences.periodLength,
                periodAnchorDate = userPreferences.periodAnchorDate
            )
            val periodRangeText = PeriodUtils.formatPeriodRange(
                currentPeriod.first, currentPeriod.second
            )

            Text(
                text = stringResource(R.string.current_period_preview, periodRangeText),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
