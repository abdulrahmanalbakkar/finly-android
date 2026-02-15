package com.finly.app.presentation.components

import androidx.compose.animation.core.spring
import androidx.compose.animation.rememberSplineBasedDecay
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.anchoredDraggable
import androidx.compose.foundation.gestures.animateTo
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue
import kotlin.math.roundToInt

/**
 * Swipe action configuration for SwipeableItemWrapper
 */
data class SwipeAction(
    val onSwipe: () -> Unit,
    val backgroundColor: Color,
    val icon: ImageVector,
    val confirmDismiss: Boolean = true // determines if the item should check confirm after click (mostly unused now, kept for compat)
)

enum class DragValue { Start, Center, End }

/**
 * Corner radius for swipe background - must match TransactionCard corner radius
 */
private val SWIPE_BACKGROUND_CORNER_RADIUS = 8.dp

/**
 * Reusable swipe-to-reveal wrapper.
 *
 * @param leftAction Action for EndToStart swipe (swipe left). Reveals on the RIGHT side.
 * @param rightAction Action for StartToEnd swipe (swipe right). Reveals on the LEFT side.
 * @param showSwipeHint If true, animates a hint on first render.
 * @param hintDirection Which direction to hint.
 * @param onHintShown Callback when hint animation completes.
 * @param isRevealed Whether this item should currently be revealed (controlled by parent).
 * @param onRevealStateChanged Callback when the reveal state changes (to DragValue.Start/End or DragValue.Center).
 * @param content The content to wrap.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SwipeableItemWrapper(
    modifier: Modifier = Modifier,
    leftAction: SwipeAction? = null,
    rightAction: SwipeAction? = null,
    showSwipeHint: Boolean = false,
    hintDirection: SwipeHintDirection = SwipeHintDirection.LEFT,
    onHintShown: () -> Unit = {},
    onRevealStateChanged: (DragValue) -> Unit = {}, 
    forceClose: Boolean = false,
    enabled: Boolean = true,
    initialState: DragValue = DragValue.Center,
    content: @Composable BoxScope.() -> Unit
) {
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val actionWidthDp = 80.dp
    val actionWidth = with(density) { actionWidthDp.toPx() }
    
    // Configure anchors
    // Center: 0
    // Start (Swipe Right / rightAction): +width
    // End (Swipe Left / leftAction): -width
    // Remember anchors to avoid unnecessary updates during recomposition (e.g. ripple effect)
    // We only rely on availability of actions, not the action data itself to avoid recreation on lambda changes
    val hasLeftAction = leftAction != null
    val hasRightAction = rightAction != null
    
    val anchors = remember(actionWidth, hasLeftAction, hasRightAction) {
        DraggableAnchors {
            DragValue.Center at 0f
            if (hasRightAction) {
                DragValue.Start at actionWidth
            }
            if (hasLeftAction) {
                DragValue.End at -actionWidth
            }
        }
    }

    val decayAnimationSpec = rememberSplineBasedDecay<Float>()
    val anchoredDraggableState = remember {
        AnchoredDraggableState(
            initialValue = initialState,
            anchors = anchors,
            positionalThreshold = { distance -> distance * 0.5f },
            velocityThreshold = { with(density) { 100.dp.toPx() } },
            snapAnimationSpec = spring(),
            decayAnimationSpec = decayAnimationSpec
        )
    }
    
    // Update anchors if actions change
    SideEffect {
        anchoredDraggableState.updateAnchors(anchors)
    }
    
    // Remember updated callback to avoid stale captures in LaunchedEffect
    val currentOnRevealStateChanged by rememberUpdatedState(onRevealStateChanged)
    
    // Notify parent of state changes
    LaunchedEffect(anchoredDraggableState) {
        snapshotFlow { anchoredDraggableState.currentValue }
            .collect { value ->
                currentOnRevealStateChanged(value)
            }
    }

    // Handle force close (when another item opens)
    LaunchedEffect(forceClose) {
        if (forceClose && anchoredDraggableState.targetValue != DragValue.Center) {
            anchoredDraggableState.animateTo(DragValue.Center)
        }
    }

    // Handle enabled state change (e.g. entering selection mode)
    LaunchedEffect(enabled) {
        if (!enabled) {
            anchoredDraggableState.animateTo(DragValue.Center)
        }
    }

    // Hint Animation Logic
    LaunchedEffect(showSwipeHint) {
        if (showSwipeHint) {
            delay(500)
            
            // Logic to animate hint depending on direction
            // Note: AnchoredDraggableState animation API is suspendable
            val peek = actionWidth
            
            suspend fun peekLeft() { // Reveal Right (End)
                anchoredDraggableState.animateTo(DragValue.End)
                delay(600)
                anchoredDraggableState.animateTo(DragValue.Center)
            }
            
            suspend fun peekRight() { // Reveal Left (Start)
                anchoredDraggableState.animateTo(DragValue.Start)
                delay(600)
                anchoredDraggableState.animateTo(DragValue.Center)
            }

            when (hintDirection) {
                SwipeHintDirection.LEFT -> if (leftAction != null) peekLeft()
                SwipeHintDirection.RIGHT -> if (rightAction != null) peekRight()
                SwipeHintDirection.BOTH -> {
                    if (leftAction != null) peekLeft()
                    if (rightAction != null) {
                        delay(200)
                        peekRight()
                    }
                }
            }
            onHintShown()
        }
    }
    
    Box(modifier = modifier) {
        val offset by remember { derivedStateOf { anchoredDraggableState.requireOffset() } }
        val progress by remember { derivedStateOf { (offset.absoluteValue / actionWidth).coerceIn(0f, 1f) } }
        val scale by remember { derivedStateOf { (0.5f + (progress * 0.5f)).coerceAtMost(1.0f) } }

        val backgroundColor by remember { derivedStateOf {
            when {
                offset > 0 && rightAction != null -> rightAction.backgroundColor
                offset < 0 && leftAction != null -> leftAction.backgroundColor
                else -> Color.Transparent
            }
        }}

        Box(
            modifier = Modifier
                .matchParentSize()
                .clip(RoundedCornerShape(SWIPE_BACKGROUND_CORNER_RADIUS))
                .background(backgroundColor)
        ) {
            // Right Action Icon (Revealed on Left when swiping Right)
            if (rightAction != null && offset > 0) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(actionWidthDp)
                        .align(Alignment.CenterStart)
                        .clickable(enabled = enabled) {
                            rightAction.onSwipe()
                            scope.launch { anchoredDraggableState.animateTo(DragValue.Center) }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = rightAction.icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.scale(scale)
                    )
                }
            }

            // Left Action Icon (Revealed on Right when swiping Left)
            if (leftAction != null && offset < 0) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(actionWidthDp)
                        .align(Alignment.CenterEnd)
                        .clickable(enabled = enabled) {
                            leftAction.onSwipe()
                            scope.launch { anchoredDraggableState.animateTo(DragValue.Center) }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = leftAction.icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.scale(scale)
                    )
                }
            }
        }

        // Foreground (Content)
        Box(
            modifier = Modifier
                .offset {
                    IntOffset(
                        x = anchoredDraggableState.requireOffset().roundToInt(),
                        y = 0
                    )
                }
                .anchoredDraggable(
                    state = anchoredDraggableState,
                    orientation = Orientation.Horizontal,
                    enabled = enabled
                )
        ) {
             content()
        }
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
