package com.finly.app.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import androidx.compose.ui.graphics.graphicsLayer
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Swipe action configuration for SwipeableItemWrapper
 */
data class SwipeAction(
    val onSwipe: () -> Unit,
    val backgroundColor: Color,
    val icon: ImageVector,
    val confirmDismiss: Boolean = true // If false, resets position after action (e.g., for confirmation dialogs)
)

/**
 * Reusable swipe-to-dismiss wrapper supporting configurable actions in both directions.
 * Includes optional swipe hint animation for first-time user guidance.
 *
 * @param leftAction Action for EndToStart swipe (swipe left in LTR). Usually delete.
 * @param rightAction Action for StartToEnd swipe (swipe right in LTR). Usually restore.
 * @param showSwipeHint If true, animates a hint on first render to show swipe is available.
 * @param hintDirection Which direction to hint (left, right, or both)
 * @param onHintShown Callback when hint animation completes
 * @param content The content to wrap
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwipeableItemWrapper(
    modifier: Modifier = Modifier,
    leftAction: SwipeAction? = null,
    rightAction: SwipeAction? = null,
    showSwipeHint: Boolean = false,
    hintDirection: SwipeHintDirection = SwipeHintDirection.LEFT,
    onHintShown: () -> Unit = {},
    content: @Composable () -> Unit
) {
    val originalLayoutDirection = LocalLayoutDirection.current
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        val density = LocalDensity.current
        
        // Hint animation offset
        val hintOffset = remember { Animatable(0f) }
        var isHintAnimating by remember { mutableStateOf(false) }
        
        // Run hint animation if requested
        LaunchedEffect(showSwipeHint) {
            if (showSwipeHint) {
                isHintAnimating = true
                delay(500) // Wait for list to settle
                
                val peekDistance = with(density) { 80.dp.toPx() }
                val targetOffset = when (hintDirection) {
                    SwipeHintDirection.LEFT -> -peekDistance
                    SwipeHintDirection.RIGHT -> peekDistance
                    SwipeHintDirection.BOTH -> -peekDistance // Default to left first
                }
                
                // Animate peek
                hintOffset.animateTo(
                    targetValue = targetOffset,
                    animationSpec = tween(durationMillis = 400)
                )
                delay(600) // Hold position
                hintOffset.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(durationMillis = 300)
                )
                
                // If both directions, also show right
                if (hintDirection == SwipeHintDirection.BOTH) {
                    delay(200)
                    hintOffset.animateTo(
                        targetValue = peekDistance,
                        animationSpec = tween(durationMillis = 400)
                    )
                    delay(600)
                    hintOffset.animateTo(
                        targetValue = 0f,
                        animationSpec = tween(durationMillis = 300)
                    )
                }
                
                onHintShown()
                isHintAnimating = false
            }
        }
        
        val dismissState = rememberSwipeToDismissBoxState(
            positionalThreshold = { with(density) { 72.dp.toPx() } },
            confirmValueChange = { dismissValue ->
                when (dismissValue) {
                    SwipeToDismissBoxValue.StartToEnd -> {
                        rightAction?.let {
                            it.onSwipe()
                            it.confirmDismiss
                        } ?: false
                    }
                    SwipeToDismissBoxValue.EndToStart -> {
                        leftAction?.let {
                            it.onSwipe()
                            it.confirmDismiss
                        } ?: false
                    }
                    else -> false
                }
            }
        )


        
        SwipeToDismissBox(
            state = dismissState,
            modifier = modifier,
            enableDismissFromStartToEnd = rightAction != null && !isHintAnimating,
            enableDismissFromEndToStart = leftAction != null && !isHintAnimating,
            backgroundContent = {
                val direction = dismissState.dismissDirection

                val currentOffset = if (hintOffset.value != 0f) {
                    hintOffset.value
                } else {
                     try { dismissState.requireOffset() } catch (e: Exception) { 0f }
                }

                val scale = (1.2f * (abs(currentOffset) / with(density) { 72.dp.toPx() })).coerceIn(0.0f, 1.2f)
                
                val color by animateColorAsState(
                    targetValue = when (direction) {
                        SwipeToDismissBoxValue.StartToEnd -> rightAction?.backgroundColor ?: Color.Transparent
                        SwipeToDismissBoxValue.EndToStart -> leftAction?.backgroundColor ?: Color.Transparent
                        else -> {
                            // Show background during hint animation
                            when {
                                hintOffset.value < 0 -> leftAction?.backgroundColor ?: Color.Transparent
                                hintOffset.value > 0 -> rightAction?.backgroundColor ?: Color.Transparent
                                else -> Color.Transparent
                            }
                        }
                    },
                    label = "swipe_background_color"
                )
                
                val icon = when (direction) {
                    SwipeToDismissBoxValue.StartToEnd -> rightAction?.icon
                    SwipeToDismissBoxValue.EndToStart -> leftAction?.icon
                    else -> {
                        // Show icon during hint animation
                        when {
                            hintOffset.value < 0 -> leftAction?.icon
                            hintOffset.value > 0 -> rightAction?.icon
                            else -> null
                        }
                    }
                }
                
                val alignment = when (direction) {
                    SwipeToDismissBoxValue.StartToEnd -> Alignment.CenterStart
                    SwipeToDismissBoxValue.EndToStart -> Alignment.CenterEnd
                    else -> {
                        // During hint animation
                        when {
                            hintOffset.value < 0 -> Alignment.CenterEnd
                            hintOffset.value > 0 -> Alignment.CenterStart
                            else -> Alignment.CenterEnd
                        }
                    }
                }
                
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(color)
                        .padding(horizontal = 20.dp),
                    contentAlignment = alignment
                ) {
                    icon?.let {
                        Icon(
                            imageVector = it,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                            }
                        )
                    }
                }
            },
            content = {
                Box(
                    modifier = Modifier.offset {
                        IntOffset(hintOffset.value.roundToInt(), 0)
                    }
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides originalLayoutDirection) {
                        content()
                    }
                }
            }
        )
    }
}

/**
 * Direction for swipe hint animation
 */
enum class SwipeHintDirection {
    LEFT,   // Hint swipe-to-left (EndToStart in LTR)
    RIGHT,  // Hint swipe-to-right (StartToEnd in LTR)
    BOTH    // Show both directions sequentially
}

/**
 * Default swipe actions for common use cases
 */
object SwipeActions {
    @Composable
    fun delete(onDelete: () -> Unit, confirmDismiss: Boolean = true) = SwipeAction(
        onSwipe = onDelete,
        backgroundColor = Color(0xffcf3637),
        icon = Icons.Default.Delete,
        confirmDismiss = confirmDismiss
    )
    
    @Composable
    fun restore(onRestore: () -> Unit, confirmDismiss: Boolean = true) = SwipeAction(
        onSwipe = onRestore,
        backgroundColor = Color(0xFF4CAF50),
        icon = Icons.Default.Refresh,
        confirmDismiss = confirmDismiss
    )

    @Composable
    fun edit(onEdit: () -> Unit, confirmDismiss: Boolean = false) = SwipeAction(
        onSwipe = onEdit,
        backgroundColor = Color(0xFF2196F3),
        icon = Icons.Default.Edit,
        confirmDismiss = confirmDismiss
    )
}
