package com.finly.app.presentation.components

import android.content.res.Configuration
import android.text.format.DateFormat
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerLayoutType
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

/**
 * Reusable Time Picker Dialog using Material3 TimePicker.
 *
 * Features:
 * - Haptic feedback on time changes
 * - Respects device 12h/24h preference
 * - Scrollable content for smaller screens
 *
 * @param title Optional title text to display above the picker
 * @param initialHour Initial hour (0-23)
 * @param initialMinute Initial minute (0-59)
 * @param onConfirm Callback when user confirms selection, receives (hour, minute)
 * @param onDismiss Callback when dialog is dismissed
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimePickerDialog(
    title: String? = null,
    initialHour: Int,
    initialMinute: Int,
    onConfirm: (hour: Int, minute: Int) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    
    var showDial by remember { mutableStateOf(true) }
    
    val configuration = LocalConfiguration.current
    
    val timePickerState = rememberTimePickerState(
        initialHour = initialHour,
        initialMinute = initialMinute,
        is24Hour = DateFormat.is24HourFormat(context)
    )
    
    Dialog(
        properties = DialogProperties(usePlatformDefaultWidth = false),
        onDismissRequest = onDismiss
    ) {
        Surface(
            modifier = Modifier.width(IntrinsicSize.Min),
            shape = MaterialTheme.shapes.extraLarge,
            color = AlertDialogDefaults.containerColor,
            tonalElevation = AlertDialogDefaults.TonalElevation
        ) {
            Column(
                modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    if (title != null) {
                        Text(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = if (isLandscape && showDial) 0.dp else 20.dp),
                            text = title,
                            style = MaterialTheme.typography.titleSmall
                        )
                    }
                
                    if (showDial) {
                        if (isLandscape) {
                            androidx.compose.ui.layout.Layout(
                                content = {
                                    TimePicker(
                                        state = timePickerState,
                                        layoutType = TimePickerLayoutType.Horizontal,
                                        modifier = Modifier.scale(0.75f)
                                    )
                                }
                            ) { measurables, constraints ->
                                val placeable = measurables.first().measure(androidx.compose.ui.unit.Constraints())
                                val width = (placeable.width * 0.75f).toInt()
                                val height = (placeable.height * 0.75f).toInt()
                                layout(width, height) {
                                    placeable.placeRelative(
                                        x = -(placeable.width - width) / 2,
                                        y = -(placeable.height - height) / 2
                                    )
                                }
                            }
                        } else {
                            TimePicker(
                                state = timePickerState,
                                layoutType = TimePickerLayoutType.Vertical
                            )
                        }
                    } else {
                        TimeInput(state = timePickerState)
                    }
                }
                
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = if (isLandscape && showDial) 0.dp else 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { showDial = !showDial }) {
                        Icon(
                            imageVector = if (showDial) Icons.Default.Keyboard else Icons.Default.Schedule,
                            contentDescription = "Toggle mode"
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(android.R.string.cancel))
                    }
                    TextButton(onClick = { onConfirm(timePickerState.hour, timePickerState.minute) }) {
                        Text(stringResource(android.R.string.ok))
                    }
                }
            }
        }
    }
}
