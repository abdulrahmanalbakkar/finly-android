package com.finly.app.presentation.settings.components

import android.text.format.DateFormat
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.finly.app.R
import com.finly.app.domain.model.UserPreferences
import java.util.Calendar

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NotificationCard(
    userPreferences: UserPreferences,
    onToggleReminder: (Boolean) -> Unit,
    onSetReminderDays: (Set<Int>) -> Unit,
    onTimeClick: () -> Unit
) {
    val context = LocalContext.current

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Reminder Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.reminder_enabled),
                    style = MaterialTheme.typography.bodyLarge
                )
                Switch(
                    checked = userPreferences.reminderEnabled,
                    onCheckedChange = onToggleReminder
                )
            }

            if (userPreferences.reminderEnabled) {
                Spacer(modifier = Modifier.height(16.dp))

                // Reminder Time
                Text(
                    text = stringResource(R.string.reminder_time),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onTimeClick() }
                ) {
                    // Format time for display
                    val timeParts = userPreferences.reminderTime.split(":")
                    val hour = timeParts[0].toIntOrNull() ?: 20
                    val minute = timeParts[1].toIntOrNull() ?: 0

                    val calendar = Calendar.getInstance().apply {
                        set(Calendar.HOUR_OF_DAY, hour)
                        set(Calendar.MINUTE, minute)
                    }
                    val formattedTime = DateFormat.getTimeFormat(context).format(calendar.time)

                    Text(
                        text = formattedTime,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(16.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Active Days
                Text(
                    text = stringResource(R.string.reminder_days),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))

                // Day chips
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val days = listOf(
                        1 to R.string.day_monday,
                        2 to R.string.day_tuesday,
                        3 to R.string.day_wednesday,
                        4 to R.string.day_thursday,
                        5 to R.string.day_friday,
                        6 to R.string.day_saturday,
                        7 to R.string.day_sunday
                    )

                    days.forEach { (dayNum, dayStringRes) ->
                        FilterChip(
                            selected = userPreferences.reminderDays.contains(dayNum),
                            onClick = {
                                val newDays = if (userPreferences.reminderDays.contains(dayNum)) {
                                    userPreferences.reminderDays - dayNum
                                } else {
                                    userPreferences.reminderDays + dayNum
                                }
                                if (newDays.isNotEmpty()) {
                                    onSetReminderDays(newDays)
                                }
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            label = {
                                Text(
                                    text = stringResource(dayStringRes),
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}
