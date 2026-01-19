package com.finly.app.presentation.settings

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.finly.app.BuildConfig
import com.finly.app.R
import com.finly.app.ui.theme.*
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import java.util.Calendar
import android.text.format.DateFormat
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import com.finly.app.common.MyDateUtils
import com.finly.app.presentation.components.TimePickerDialog


@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    onNavigateUp: () -> Unit,
    onNavigateToDeletedItems: () -> Unit,
    scrollToPayPeriod: Boolean = false,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val deletedItemsCount by viewModel.deletedItemsCount.collectAsState()
    val context = LocalContext.current
    
    // Dialog states
    var showTimePicker by rememberSaveable { mutableStateOf(false) }
    var showLanguageDialog by rememberSaveable { mutableStateOf(false) }
    var showPrivacyDialog by rememberSaveable { mutableStateOf(false) }

    val listState = androidx.compose.foundation.lazy.rememberLazyListState()
    
    // Animation state for highlighting the section
    val highlightColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
    val transparentColor = Color.Transparent
    val payPeriodBackgroundColor = remember { Animatable(transparentColor) }

    // Track if we've already scrolled to pay period (survives activity recreation)
    var hasScrolledToPayPeriod by rememberSaveable { mutableStateOf(false) }

    // Scroll to Pay Period section if requested (only once)
    LaunchedEffect(scrollToPayPeriod) {
        if (scrollToPayPeriod && !hasScrolledToPayPeriod) {
            hasScrolledToPayPeriod = true
            listState.animateScrollToItem(index = 4)

            // Flash animation to indicate the section
            delay(200)
            payPeriodBackgroundColor.animateTo(highlightColor, animationSpec = tween(400))
            delay(600)
            payPeriodBackgroundColor.animateTo(transparentColor, animationSpec = tween(800))
        }
    }

    val languages = listOf(
        "system" to stringResource(R.string.system_default),
        "en" to "English",
        "tr" to "Türkçe",
        "ar" to "العربية",
        "de" to "Deutsch",
        "hi" to "हिन्दी",
        "fr" to "Français",
        "es" to "Español",
        "id" to "Bahasa Indonesia",
        "it" to "Italiano",
        "nl" to "Nederlands",
        "pt" to "Português",
        "ru" to "Русский",
        "ja" to "日本語",
        "zh" to "中文",
        "ko" to "한국어"
    )

    // Launcher for creating a backup file
    val backupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        uri?.let {
            context.contentResolver.openOutputStream(it)?.let { outputStream ->
                viewModel.backupData(outputStream)
            }
        }
    }

    // Launcher for opening a backup file to restore
    val restoreLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            context.contentResolver.openInputStream(it)?.let { inputStream ->
                viewModel.restoreData(inputStream)
            }
        }
    }

    // Permission launcher for notifications
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            viewModel.setReminderEnabled(true, context)
        } else {
            // Permission denied
            viewModel.setReminderEnabled(false, context)
            Toast.makeText(context, R.string.notification_permission_required, Toast.LENGTH_SHORT).show()
        }
    }

    // Show toast messages for backup/restore status
    LaunchedEffect(state.backupRestoreMessage) {
        state.backupRestoreMessage?.let { message ->
            val toastMessage = when (message) {
                "backup_success" -> context.getString(R.string.backup_success)
                "backup_error" -> context.getString(R.string.backup_error)
                "restore_success" -> context.getString(R.string.restore_success)
                "restore_error" -> context.getString(R.string.restore_error)
                else -> message
            }
            Toast.makeText(context, toastMessage, Toast.LENGTH_SHORT).show()
            viewModel.clearBackupRestoreMessage()
        }
    }

    // Check notification permission on screen load (Android 13+)
    // If permission was revoked, automatically disable the reminder
    LaunchedEffect(state.userPreferences.reminderEnabled) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (state.userPreferences.reminderEnabled &&
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                // Permission not granted but reminder is enabled - disable it
                viewModel.setReminderEnabled(false, context)
                Toast.makeText(context, R.string.notification_permission_required, Toast.LENGTH_SHORT).show()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_title)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateUp) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                            modifier = Modifier.scale(if (androidx.compose.ui.platform.LocalLayoutDirection.current == androidx.compose.ui.unit.LayoutDirection.Rtl) -1f else 1f, 1f)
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
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 600.dp) // Constrain width
                        .padding(paddingValues)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // ==========================================
                    // 1. APPEARANCE (Theme + Color Theme combined)
                    // ==========================================
                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Palette,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.appearance_settings),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }

                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                // Theme sub-section with segmented buttons
                                Text(
                                    text = stringResource(R.string.theme_settings),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                
                                val themes = listOf(
                                    "system" to stringResource(R.string.system_default),
                                    "light" to stringResource(R.string.theme_light),
                                    "dark" to stringResource(R.string.theme_dark)
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    themes.forEach { (code, name) ->
                                        androidx.compose.material3.FilterChip(
                                            selected = state.userPreferences.theme == code,
                                            onClick = { viewModel.setTheme(code) },
                                            label = {
                                                Text(
                                                    text = name,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    maxLines = 1
                                                )
                                            },
                                            colors = androidx.compose.material3.FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                            )
                                        )
                                    }
                                }
                                
                                // Divider between Theme and Color Theme
                                Spacer(modifier = Modifier.height(12.dp))
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                                Spacer(modifier = Modifier.height(12.dp))
                                
                                // Color Theme sub-section with horizontal colored circles
                                Text(
                                    text = stringResource(R.string.color_theme_settings),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                
                                val isDark = when (state.userPreferences.theme) {
                                    "dark" -> true
                                    "light" -> false
                                    else -> isSystemInDarkTheme()
                                }

                                val colorThemes = listOf(
                                    "green" to (if (isDark) GreenPrimaryDark else GreenPrimaryLight),
                                    "blue" to (if (isDark) BluePrimaryDark else BluePrimaryLight),
                                    "purple" to (if (isDark) PurplePrimaryDark else PurplePrimaryLight),
                                    "orange" to (if (isDark) OrangePrimaryDark else OrangePrimaryLight),
                                    "red" to (if (isDark) RedPrimaryDark else RedPrimaryLight),
                                    "grey" to (if (isDark) GreyPrimaryDark else GreyPrimaryLight)
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    colorThemes.forEach { (code, color) ->
                                        val isSelected = state.userPreferences.colorScheme == code
                                        Box(
                                            modifier = Modifier
                                                .size(if (isSelected) 44.dp else 36.dp)
                                                .background(
                                                    color = color,
                                                    shape = CircleShape
                                                )
                                                .then(
                                                    if (isSelected) {
                                                        Modifier.background(
                                                            color = Color.Transparent,
                                                            shape = CircleShape
                                                        )
                                                    } else Modifier
                                                )
                                                .clickable {
                                                    viewModel.setColorScheme(code) {
                                                        (context as? android.app.Activity)?.recreate()
                                                    }
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (isSelected) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // ==========================================
                    // 2. REMINDERS SETTINGS
                    // ==========================================
                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.reminders_settings),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }

                    item {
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
                                    androidx.compose.material3.Switch(
                                        checked = state.userPreferences.reminderEnabled,
                                        onCheckedChange = { enabled ->
                                            if (enabled) {
                                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                                    if (ContextCompat.checkSelfPermission(
                                                            context,
                                                            Manifest.permission.POST_NOTIFICATIONS
                                                        ) == PackageManager.PERMISSION_GRANTED
                                                    ) {
                                                        viewModel.setReminderEnabled(true, context)
                                                    } else {
                                                        // Request permission
                                                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                                    }
                                                } else {
                                                    viewModel.setReminderEnabled(true, context)
                                                }
                                            } else {
                                                viewModel.setReminderEnabled(false, context)
                                            }
                                        }
                                    )
                                }

                                if (state.userPreferences.reminderEnabled) {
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
                                            .clickable { showTimePicker = true }
                                    ) {
                                        // Format time for display
                                        val timeParts = state.userPreferences.reminderTime.split(":")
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
                                            androidx.compose.material3.FilterChip(
                                                selected = state.userPreferences.reminderDays.contains(dayNum),
                                                onClick = {
                                                    val newDays = if (state.userPreferences.reminderDays.contains(dayNum)) {
                                                        state.userPreferences.reminderDays - dayNum
                                                    } else {
                                                        state.userPreferences.reminderDays + dayNum
                                                    }
                                                    if (newDays.isNotEmpty()) {
                                                        viewModel.setReminderDays(newDays, context)
                                                    }
                                                },
                                                colors = androidx.compose.material3.FilterChipDefaults.filterChipColors(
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

                    // ==========================================
                    // PAY PERIOD SETTINGS
                    // ==========================================
                    item {
                        var showPayPeriodHelp by rememberSaveable { mutableStateOf(false) }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.DateRange,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.pay_period_title),
                                style = MaterialTheme.typography.titleMedium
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
                        }
                        
                        if (showPayPeriodHelp) {
                            androidx.compose.material3.AlertDialog(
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

                    item {
                        Box(modifier = Modifier.fillMaxWidth()) {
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
                                        androidx.compose.material3.FilterChip(
                                            selected = state.userPreferences.periodType == code,
                                            onClick = { viewModel.setPeriodType(code) },
                                            label = {
                                                Text(
                                                    text = name,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    maxLines = 1
                                                )
                                            },
                                            colors = androidx.compose.material3.FilterChipDefaults.filterChipColors(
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
                                if (state.userPreferences.periodType != "custom") {
                                    Text(
                                        text = stringResource(R.string.period_start_day),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                }

                                when (state.userPreferences.periodType) {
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
                                                val currentDayRes = daysOfWeek.find { it.first == state.userPreferences.periodStartDayOfWeek }?.second
                                                Text(
                                                    text = currentDayRes?.let { stringResource(it) } ?: "",
                                                    style = MaterialTheme.typography.bodyLarge,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                                    contentDescription = null
                                                )
                                            }
                                        }

                                        if (showDayPicker) {
                                            androidx.compose.material3.AlertDialog(
                                                onDismissRequest = { showDayPicker = false },
                                                confirmButton = {
                                                    TextButton(onClick = { showDayPicker = false }) {
                                                        Text(stringResource(R.string.cancel))
                                                    }
                                                },
                                                title = {
                                                    Text(stringResource(R.string.select_start_day))
                                                },
                                                text = {
                                                    FlowRow(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .verticalScroll(rememberScrollState()),
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        daysOfWeek.forEach { (dayNum, dayStringRes) ->
                                                            androidx.compose.material3.FilterChip(
                                                                selected = state.userPreferences.periodStartDayOfWeek == dayNum,
                                                                onClick = {
                                                                    viewModel.setPeriodStartDayOfWeek(dayNum)
                                                                    showDayPicker = false
                                                                },
                                                                label = {
                                                                    Text(
                                                                        text = stringResource(dayStringRes),
                                                                        style = MaterialTheme.typography.labelMedium
                                                                    )
                                                                },
                                                                colors = androidx.compose.material3.FilterChipDefaults.filterChipColors(
                                                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                                                )
                                                            )
                                                        }
                                                    }
                                                }
                                            )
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
                                            val currentAnchor = state.userPreferences.periodAnchorDate ?: System.currentTimeMillis()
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
                                                    Row(
                                                        modifier = Modifier.padding(16.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            text = dateString,
                                                            style = MaterialTheme.typography.bodyLarge,
                                                            modifier = Modifier.weight(1f)
                                                        )
                                                        Icon(
                                                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                                            contentDescription = null
                                                        )
                                                    }
                                                }
                                            }

                                            if (showDatePicker) {
                                                val datePickerState = rememberDatePickerState(
                                                    initialSelectedDateMillis = currentAnchor
                                                )
                                                
                                                DatePickerDialog(
                                                    onDismissRequest = { showDatePicker = false },
                                                    confirmButton = {
                                                        TextButton(
                                                            onClick = {
                                                                datePickerState.selectedDateMillis?.let {
                                                                    viewModel.setPeriodAnchorDate(it)
                                                                }
                                                                showDatePicker = false
                                                            }
                                                        ) {
                                                            Text(stringResource(android.R.string.ok))
                                                        }
                                                    },
                                                    dismissButton = {
                                                        TextButton(onClick = { showDatePicker = false }) {
                                                            Text(stringResource(R.string.cancel))
                                                        }
                                                    }
                                                ) {
                                                    DatePicker(state = datePickerState)
                                                }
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
                                                    Row(
                                                        modifier = Modifier.padding(16.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            text = if (state.userPreferences.periodLength == 365) 
                                                                stringResource(R.string.period_length_yearly) 
                                                            else 
                                                                pluralStringResource(R.plurals.period_length_days, state.userPreferences.periodLength, state.userPreferences.periodLength),
                                                            style = MaterialTheme.typography.bodyLarge,
                                                            modifier = Modifier.weight(1f)
                                                        )
                                                        Icon(
                                                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                                            contentDescription = null
                                                        )
                                                    }
                                                }
                                            }

                                            if (showLengthPicker) {
                                                PeriodLengthPickerDialog(
                                                    currentLength = state.userPreferences.periodLength,
                                                    onDismiss = { showLengthPicker = false },
                                                    onConfirm = { newLength ->
                                                        viewModel.setPeriodLength(newLength)
                                                        showLengthPicker = false
                                                    }
                                                )
                                            }
                                        }
                                    }
                                    "monthly" -> {
                                        var showDayPicker by rememberSaveable { mutableStateOf(false) } // Renamed locally to avoid conflict if reused, but here it's inside when block
                                        
                                        OutlinedCard(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { showDayPicker = true }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(16.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = state.userPreferences.periodStartDayOfMonth.toString(),
                                                    style = MaterialTheme.typography.bodyLarge,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                                    contentDescription = null
                                                )
                                            }
                                        }
                                        
                                        if (showDayPicker) {
                                            androidx.compose.material3.AlertDialog(
                                                onDismissRequest = { showDayPicker = false },
                                                confirmButton = {},
                                                title = { 
                                                    Text(
                                                        stringResource(R.string.select_start_day),
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) 
                                                },
                                                text = {
                                                    // 7-column grid for days (like a calendar week)
                                                    Column(
                                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                                    ) {
                                                        (1..28).chunked(7).forEach { week ->
                                                            Row(
                                                                modifier = Modifier.fillMaxWidth(),
                                                                horizontalArrangement = Arrangement.SpaceEvenly
                                                            ) {
                                                                week.forEach { day ->
                                                                    val isSelected = state.userPreferences.periodStartDayOfMonth == day
                                                                    Box(
                                                                        modifier = Modifier
                                                                            .size(40.dp)
                                                                            .background(
                                                                                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                                                                shape = CircleShape
                                                                            )
                                                                            .clickable {
                                                                                viewModel.setPeriodStartDayOfMonth(day)
                                                                                showDayPicker = false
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
                                                    }
                                                }
                                            )
                                        }
                                    }
                                    // No additional UI for monthly (day selector managed above)
                                }

                                // Period Preview
                                Spacer(modifier = Modifier.height(12.dp))
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                                Spacer(modifier = Modifier.height(12.dp))
                                
                                val periodType = when (state.userPreferences.periodType) {
                                    "weekly" -> com.finly.app.domain.model.PeriodType.WEEKLY
                                    "custom" -> com.finly.app.domain.model.PeriodType.CUSTOM
                                    else -> com.finly.app.domain.model.PeriodType.MONTHLY
                                }
                                val currentPeriod = com.finly.app.common.PeriodUtils.calculatePeriodBoundaries(
                                    periodType = periodType,
                                    periodStartDayOfMonth = state.userPreferences.periodStartDayOfMonth,
                                    periodStartDayOfWeek = state.userPreferences.periodStartDayOfWeek,
                                    periodLength = state.userPreferences.periodLength,
                                    periodAnchorDate = state.userPreferences.periodAnchorDate
                                )
                                val periodRangeText = com.finly.app.common.PeriodUtils.formatPeriodRange(
                                    currentPeriod.first, currentPeriod.second
                                )
                                
                                Text(
                                    text = stringResource(R.string.current_period_preview, periodRangeText),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        
                        // Highlight overlay
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(payPeriodBackgroundColor.value, CardDefaults.shape)
                        )
                    }
                }

                    // ==========================================
                    // 3. DATA MANAGEMENT (with Deleted Items inside)
                    // ==========================================
                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Storage,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.data_management),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }

                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // Deleted Items row
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            color = MaterialTheme.colorScheme.surface,
                                            shape = MaterialTheme.shapes.medium
                                        )
                                        .clickable { onNavigateToDeletedItems() }
                                        .padding(horizontal = 12.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = stringResource(R.string.deleted_items_title),
                                        style = MaterialTheme.typography.bodyLarge,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                color = if (deletedItemsCount > 0) 
                                                    MaterialTheme.colorScheme.primary 
                                                else 
                                                    MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                                                shape = CircleShape
                                            )
                                            .padding(horizontal = 10.dp, vertical = 4.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = deletedItemsCount.toString(),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (deletedItemsCount > 0) 
                                                MaterialTheme.colorScheme.onPrimary 
                                            else 
                                                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = null,
                                        modifier = Modifier.size(24.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                                
                                Button(
                                    onClick = {
                                        backupLauncher.launch("finly_backup_${MyDateUtils.getBackupDate()}.json")
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(text = stringResource(R.string.backup_data))
                                }

                                OutlinedButton(
                                    onClick = {
                                        restoreLauncher.launch(arrayOf("application/json"))
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(text = stringResource(R.string.restore_data))
                                }
                            }
                        }
                    }

                    // ==========================================
                    // 4. LANGUAGE SETTINGS (First - one-time setup)
                    // ==========================================
                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Language,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.language_settings),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }

                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showLanguageDialog = true },
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(16.dp)
                                    .fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = stringResource(R.string.language_settings),
                                    style = MaterialTheme.typography.bodyLarge
                                )

                                val currentLanguageName = languages.find { it.first == state.userPreferences.languageCode }?.second
                                    ?: stringResource(R.string.system_default)

                                Text(
                                    text = currentLanguageName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    // ==========================================
                    // 5. ABOUT SECTION
                    // ==========================================
                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.about_section),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }

                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showPrivacyDialog = true },
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // Privacy Policy row
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = stringResource(R.string.privacy_policy),
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.app_version, BuildConfig.VERSION_NAME),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
    }
    
    // Language Selection Dialog
    if (showLanguageDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            confirmButton = {
                TextButton(onClick = { showLanguageDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
            title = { Text(stringResource(R.string.language_settings)) },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 400.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    languages.forEach { (code, name) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .selectable(
                                    selected = state.userPreferences.languageCode == code,
                                    onClick = {
                                        viewModel.setLanguage(code)
                                        showLanguageDialog = false
                                    },
                                    role = Role.RadioButton
                                )
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = state.userPreferences.languageCode == code,
                                onClick = null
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
        )
    }

    // Time Picker Dialog
    if (showTimePicker) {
        val timeParts = state.userPreferences.reminderTime.split(":")
        val initialHour = timeParts[0].toIntOrNull() ?: 20
        val initialMinute = timeParts[1].toIntOrNull() ?: 0
        
        TimePickerDialog(
            title = stringResource(R.string.reminder_time),
            initialHour = initialHour,
            initialMinute = initialMinute,
            onConfirm = { hour, minute ->
                val hourStr = hour.toString().padStart(2, '0')
                val minuteStr = minute.toString().padStart(2, '0')
                viewModel.setReminderTime("$hourStr:$minuteStr", context)
                showTimePicker = false
            },
            onDismiss = { showTimePicker = false }
        )
    }

    // Privacy Policy Dialog
    if (showPrivacyDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            confirmButton = {
                TextButton(onClick = { showPrivacyDialog = false }) {
                    Text(stringResource(android.R.string.ok))
                }
            },
            title = { Text(stringResource(R.string.privacy_policy)) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = stringResource(R.string.privacy_policy_content),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        )
    }
}
