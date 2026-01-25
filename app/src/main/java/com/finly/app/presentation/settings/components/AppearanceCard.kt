package com.finly.app.presentation.settings.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.finly.app.R
import com.finly.app.domain.model.UserPreferences
import com.finly.app.ui.theme.BluePrimaryDark
import com.finly.app.ui.theme.BluePrimaryLight
import com.finly.app.ui.theme.GreenPrimaryDark
import com.finly.app.ui.theme.GreenPrimaryLight
import com.finly.app.ui.theme.GreyPrimaryDark
import com.finly.app.ui.theme.GreyPrimaryLight
import com.finly.app.ui.theme.OrangePrimaryDark
import com.finly.app.ui.theme.OrangePrimaryLight
import com.finly.app.ui.theme.PurplePrimaryDark
import com.finly.app.ui.theme.PurplePrimaryLight
import com.finly.app.ui.theme.RedPrimaryDark
import com.finly.app.ui.theme.RedPrimaryLight

@Composable
fun AppearanceCard(
    userPreferences: UserPreferences,
    onSetTheme: (String) -> Unit,
    onSetColorScheme: (String) -> Unit
) {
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
                    FilterChip(
                        selected = userPreferences.theme == code,
                        onClick = { onSetTheme(code) },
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

            val isDark = when (userPreferences.theme) {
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
                    val isSelected = userPreferences.colorScheme == code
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
                            .clickable { onSetColorScheme(code) },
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
