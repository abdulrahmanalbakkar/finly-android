package com.finly.app.presentation.settings.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.finly.app.R

@Composable
fun LanguageCard(
    currentLanguageCode: String,
    onClick: () -> Unit
) {
    val languages = listOf(
        "system" to stringResource(R.string.system_default),
        "en" to "English",
        "ar" to "العربية",
        "tr" to "Türkçe",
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

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.language_settings),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            val currentLanguageName = languages.find { it.first == currentLanguageCode }?.second
                ?: stringResource(R.string.system_default)

            Text(
                text = currentLanguageName,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
