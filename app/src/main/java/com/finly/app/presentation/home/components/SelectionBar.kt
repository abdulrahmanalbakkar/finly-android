package com.finly.app.presentation.home.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finly.app.common.CurrencyFormatter
import com.finly.app.domain.model.Transaction
import com.finly.app.domain.model.TransactionType
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun SelectionSummaryBar(
    transactions: List<Transaction>,
    selectedIds: Set<Int>,
    onClear: () -> Unit,
    onSelectAll: () -> Unit,
    onDelete: () -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedCount = selectedIds.size
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val configuration = LocalConfiguration.current
    
    // Calculate screen height and positions
    val screenHeightPx = with(density) { configuration.screenHeightDp.dp.toPx() }
    var cardHeightPx by remember { mutableFloatStateOf(0f) }
    
    // Position state: false = bottom, true = top (survives configuration changes)
    var isAtTop by rememberSaveable { mutableStateOf(false) }
    
    // Get status bar height for proper top padding
    val statusBarHeightPx = WindowInsets.statusBars.getTop(density)
    
    // Get navigation bar height for proper bottom padding
    val navBarHeightPx = WindowInsets.navigationBars.getBottom(density)
    
    // The offset to move bar from bottom to top (negative value moves up)
    // Accounts for bar height and padding (32dp base + status bar)
    val topPaddingPx = with(density) { 32.dp.toPx() } + statusBarHeightPx
    val bottomPaddingPx = with(density) { 16.dp.toPx() } + navBarHeightPx
    val topPositionOffset = -(screenHeightPx - cardHeightPx - topPaddingPx - bottomPaddingPx)
    
    // Animated offset for smooth transitions
    val offsetY = remember { Animatable(0f) }
    
    // Threshold for triggering position change
    val dragThresholdPx = with(density) { 80.dp.toPx() }
    
    // Animate to target position when isAtTop or screen dimensions change
    LaunchedEffect(isAtTop, topPositionOffset) {
        val target = if (isAtTop) topPositionOffset else 0f
        offsetY.animateTo(target, animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ))
    }
    
    Card(
        modifier = modifier
            .fillMaxWidth(0.95f)
            .onGloballyPositioned { coordinates ->
                cardHeightPx = coordinates.size.height.toFloat()
            }
            .offset { IntOffset(0, offsetY.value.roundToInt()) }
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragEnd = {
                        scope.launch {
                            val currentOffset = offsetY.value
                            val targetPosition = if (isAtTop) topPositionOffset else 0f
                            val dragDistance = currentOffset - targetPosition
                            
                            // Check if dragged far enough to change position
                            val shouldToggle = if (isAtTop) {
                                dragDistance > dragThresholdPx // Dragged down from top
                            } else {
                                dragDistance < -dragThresholdPx // Dragged up from bottom
                            }
                            
                            if (shouldToggle) {
                                isAtTop = !isAtTop
                            } else {
                                // Spring back to current position
                                offsetY.animateTo(targetPosition, animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioNoBouncy,
                                    stiffness = Spring.StiffnessMedium
                                ))
                            }
                        }
                    },
                    onDragCancel = {
                        scope.launch {
                            val target = if (isAtTop) topPositionOffset else 0f
                            offsetY.animateTo(target, animationSpec = spring(
                                stiffness = Spring.StiffnessMedium
                            ))
                        }
                    },
                    onVerticalDrag = { change, dragAmount ->
                        change.consume()
                        scope.launch {
                            // Clamp drag within reasonable bounds
                            val newOffset = (offsetY.value + dragAmount)
                                .coerceIn(topPositionOffset - 50f, 50f)
                            offsetY.snapTo(newOffset)
                        }
                    }
                )
            },
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(6.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Column {
            // Drag handle indicator
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(32.dp)
                        .height(4.dp)
                        .background(
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                            RoundedCornerShape(2.dp)
                        )
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left: Selection count, divider, and summary
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    // Selection count
                    Text(
                        text = "$selectedCount",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 24.sp
                    )

                    // Vertical divider
                    VerticalDivider(
                        modifier = Modifier
                            .height(36.dp)
                            .width(1.5.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                    )

                    // Summary info
                    val groups = transactions
                        .filter { it.id in selectedIds }
                        .groupBy { it.currencyCode }
                        .toList()
                        .take(3)

                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        if (groups.size == 1) {
                            // Single currency - horizontal layout
                            val (currency, items) = groups.first()
                            val income = items.filter { it.type == TransactionType.INCOME }
                                .sumOf { it.amount }
                            val expense = items.filter { it.type == TransactionType.EXPENSE }
                                .sumOf { it.amount }
                            val net = income - expense
                            val sign = if (net >= 0) "+" else "-"

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = currency,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 13.sp
                                )

                                Text(
                                    text = "$sign${
                                        CurrencyFormatter.formatAmount(
                                            kotlin.math.abs(
                                                net
                                            )
                                        )
                                    }",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 15.sp
                                )
                            }
                        } else {
                            // Multiple currencies - vertical layout
                            Column(
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                groups.forEach { (currency, items) ->
                                    val income = items.filter { it.type == TransactionType.INCOME }
                                        .sumOf { it.amount }
                                    val expense =
                                        items.filter { it.type == TransactionType.EXPENSE }
                                            .sumOf { it.amount }
                                    val net = income - expense
                                    val sign = if (net >= 0) "+" else "-"

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = currency,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontSize = 12.sp
                                        )

                                        Text(
                                            text = "$sign${
                                                CurrencyFormatter.formatAmount(
                                                    kotlin.math.abs(
                                                        net
                                                    )
                                                )
                                            }",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontSize = 14.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Right: Action icons (compact, no spacing)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(0.dp),
                    modifier = Modifier.padding(end = 0.dp).offset(x = 8.dp)
                ) {
                    // Share
                    IconButton(
                        onClick = onShare,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = stringResource(com.finly.app.R.string.share),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Delete
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = stringResource(com.finly.app.R.string.delete),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Close
                    IconButton(
                        onClick = onClear,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = stringResource(com.finly.app.R.string.clear_selection),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
