package com.finly.app.presentation.settings

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.finly.app.BuildConfig
import com.finly.app.R
import com.finly.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateUp: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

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
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 600.dp) // Constrain width
                        .padding(paddingValues)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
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
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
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

                    // Color Theme Settings Section
                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = stringResource(R.string.color_theme_settings),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                val isDark = when (state.userPreferences.theme) {
                                    "dark" -> true
                                    "light" -> false
                                    else -> isSystemInDarkTheme()
                                }

                                val colorThemes = listOf(
                                    Triple("green", stringResource(R.string.color_theme_green), if (isDark) GreenPrimaryDark else GreenPrimaryLight),
                                    Triple("blue", stringResource(R.string.color_theme_blue), if (isDark) BluePrimaryDark else BluePrimaryLight),
                                    Triple("purple", stringResource(R.string.color_theme_purple), if (isDark) PurplePrimaryDark else PurplePrimaryLight),
                                    Triple("orange", stringResource(R.string.color_theme_orange), if (isDark) OrangePrimaryDark else OrangePrimaryLight),
                                    Triple("red", stringResource(R.string.color_theme_red), if (isDark) RedPrimaryDark else RedPrimaryLight),
                                    Triple("grey", stringResource(R.string.color_theme_grey), if (isDark) GreyPrimaryDark else GreyPrimaryLight)
                                )

                                colorThemes.forEach { (code, name, color) ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .selectable(
                                                selected = state.userPreferences.colorScheme == code,
                                                onClick = {
                                                    viewModel.setColorScheme(code) {
                                                        // Recreate activity to apply new color scheme
                                                        (context as? android.app.Activity)?.recreate()
                                                    }
                                                },
                                                role = Role.RadioButton
                                            )
                                            .padding(vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = state.userPreferences.colorScheme == code,
                                            onClick = null // Handled by Row selectable
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        
                                        // Color Preview Circle
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .background(color, CircleShape)
                                        )
                                        
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            text = name,
                                            style = MaterialTheme.typography.bodyLarge
                                        )
                                    }
                                }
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
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                val languages = listOf(
                                    "system" to stringResource(R.string.system_default),
                                    "en" to "English",
                                    "tr" to "Türkçe",
                                    "ar" to "العربية",
                                    "hi" to "हिन्दी",
                                    "fr" to "Français",
                                    "es" to "Español",
                                    "pt" to "Português",
                                    "ru" to "Русский",
                                    "ja" to "日本語",
                                    "zh" to "中文",
                                    "ko" to "한국어"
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

                    // Data Management Section
                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = stringResource(R.string.data_management),
                            style = MaterialTheme.typography.titleMedium
                        )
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
                                Button(
                                    onClick = {
                                        backupLauncher.launch("finly_backup.json")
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
}
