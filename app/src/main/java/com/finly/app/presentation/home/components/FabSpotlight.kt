package com.finly.app.presentation.home.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.finly.app.R

/**
 * A spotlight overlay that darkens the screen and highlights the FAB area.
 * Used to draw attention to the "Add Transaction" button for first-time users.
 */
@Composable
fun FabSpotlightOverlay(
    onDismiss: () -> Unit,
    onFabClick: () -> Unit,
    isLandscape: Boolean,
    modifier: Modifier = Modifier
) {
    // FAB size and position constants (matches Material3 FAB defaults)
    val fabSize = 56.dp
    val fabMargin = 16.dp
    val spotlightRadius = 40.dp // Slightly larger than FAB for breathing room
    
    // Get navigation bar insets for three-key navigation support
    // In portrait mode, nav bar is at bottom; in landscape, it's on the right
    val density = LocalDensity.current
    val navBarInsets = WindowInsets.navigationBars
    val navBarHeight = with(density) { navBarInsets.getBottom(density).toDp() }
    val navBarWidth = with(density) { navBarInsets.getRight(density, androidx.compose.ui.unit.LayoutDirection.Ltr).toDp() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) { onDismiss() }
    ) {
        // Semi-transparent dark overlay with a cut-out circle for the FAB
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = 0.99f } // Required for BlendMode.Clear to work
        ) {
            // Calculate navigation bar dimensions in pixels
            val navBarHeightPx = with(density) { navBarHeight.toPx() }
            val navBarWidthPx = with(density) { navBarWidth.toPx() }
            
            // Calculate FAB center position (bottom-right corner, accounting for nav bar)
            // In portrait: nav bar is at bottom. In landscape: nav bar is on the right.
            val fabCenterX = size.width - fabMargin.toPx() - (fabSize.toPx() / 2) - navBarWidthPx
            val fabCenterY = size.height - fabMargin.toPx() - (fabSize.toPx() / 2) - navBarHeightPx

            // Draw dark overlay
            drawRect(
                color = Color.Black.copy(alpha = 0.7f),
                size = size
            )

            // Cut out a circle where the FAB is
            drawCircle(
                color = Color.Transparent,
                radius = spotlightRadius.toPx(),
                center = Offset(fabCenterX, fabCenterY),
                blendMode = BlendMode.Clear
            )
        }

        // Tooltip card positioned above the FAB
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    end = fabMargin + navBarWidth,
                    bottom = fabMargin + fabSize + 16.dp + navBarHeight
                ),
            contentAlignment = Alignment.BottomEnd
        ) {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Text(
                    text = stringResource(R.string.fab_spotlight_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
            }
        }

        // Clickable FAB area (transparent but captures clicks)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    end = fabMargin + navBarWidth,
                    bottom = fabMargin + navBarHeight
                ),
            contentAlignment = Alignment.BottomEnd
        ) {
            Box(
                modifier = Modifier
                    .size(fabSize)
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ) { onFabClick() }
            )
        }
    }
}
