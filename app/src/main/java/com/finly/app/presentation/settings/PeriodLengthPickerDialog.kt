package com.finly.app.presentation.settings

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finly.app.common.NumberFormatter
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest

@Composable
fun PeriodLengthPickerDialog(
    currentLength: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    var selectedLength by remember { mutableIntStateOf(currentLength) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(com.finly.app.R.string.select_number_of_days),
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Spacer(modifier = Modifier.height(16.dp))
                
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Decrease Button
                    RepeatingIconButton(
                        onClick = {
                            if (selectedLength > 1) selectedLength--
                        },
                        enabled = selectedLength > 1
                    ) {
                         Icon(
                             imageVector = Icons.Default.Remove,
                             contentDescription = stringResource(com.finly.app.R.string.decrease_days)
                         )
                    }

                    // Number Display
                    Text(
                        text = NumberFormatter.formatInt(selectedLength),
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.width(100.dp), // Fixed width to prevent jitter
                        textAlign = TextAlign.Center
                    )

                    // Increase Button
                    RepeatingIconButton(
                        onClick = {
                            if (selectedLength < 365) selectedLength++
                        },
                        enabled = selectedLength < 365
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = stringResource(com.finly.app.R.string.increase_days)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (selectedLength == 365) stringResource(com.finly.app.R.string.period_length_yearly) else pluralStringResource(com.finly.app.R.plurals.period_length_days_label, selectedLength),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(selectedLength) }
            ) {
                Text(stringResource(android.R.string.ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(android.R.string.cancel))
            }
        }
    )
}

@Composable
fun RepeatingIconButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    enabled: Boolean = true,
    content: @Composable () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val currentOnClick by rememberUpdatedState(onClick)
    val haptic = LocalHapticFeedback.current

    LaunchedEffect(interactionSource, enabled) {
        interactionSource.interactions.collectLatest { interaction ->
            when (interaction) {
                is PressInteraction.Press -> {
                    // Initial click
                    if (enabled) {
                        currentOnClick()
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        
                        // Wait before starting auto-repeat (standard long-press delay)
                        delay(500) 
                        
                        var currentDelay = 300L // Start at a comfortable pace
                        val minDelay = 10L // Still allows reaching max speed
                        val accelerationFactor = 0.9f // Smoother acceleration curve (10% reduction per step)

                        while (enabled) { // Logic relies on the coroutine being cancelled on release
                            currentOnClick()
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            delay(currentDelay)
                            
                            // Accelerate
                            currentDelay = (currentDelay * accelerationFactor).toLong().coerceAtLeast(minDelay)
                        }
                    }
                }
            }
        }
    }

    FilledTonalIconButton(
        onClick = {}, // Handled by interaction source
        modifier = modifier.size(56.dp), // Larger touch target
        enabled = enabled,
        shape = RoundedCornerShape(16.dp),
        interactionSource = interactionSource
    ) {
        content()
    }
}
