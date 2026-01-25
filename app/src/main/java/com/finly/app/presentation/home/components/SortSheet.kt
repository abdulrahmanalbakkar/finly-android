package com.finly.app.presentation.home.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.finly.app.R
import com.finly.app.domain.model.SortOption

@Composable
fun SortBottomSheet(
    currentSort: SortOption,
    onSortSelected: (SortOption) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 32.dp)
    ) {
        Text(
            text = stringResource(R.string.sort_by),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 8.dp)
        )
        
        SortOption.values().forEach { option ->
            ListItem(
                headlineContent = {
                    Text(
                        text = when (option) {
                            SortOption.NEWEST -> stringResource(R.string.sort_newest)
                            SortOption.OLDEST -> stringResource(R.string.sort_oldest)
                            SortOption.HIGHEST_AMOUNT -> stringResource(R.string.sort_highest)
                            SortOption.LOWEST_AMOUNT -> stringResource(R.string.sort_lowest)
                        }
                    )
                },
                leadingContent = {
                    RadioButton(
                        selected = option == currentSort,
                        onClick = null
                    )
                },
                modifier = Modifier.clickable { onSortSelected(option) },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent)
            )
        }
    }
}
