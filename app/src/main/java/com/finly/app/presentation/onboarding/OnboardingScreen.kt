package com.finly.app.presentation.onboarding

import android.content.res.Configuration
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finly.app.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Data class representing a single onboarding page.
 */
data class OnboardingPage(
    val stepNumber: Int,
    val titleRes: Int,
    val descriptionRes: Int
)

/**
 * Main onboarding screen - clean, minimal design using app theme.
 * Adapts layout for portrait and landscape orientations.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(
    onFinished: () -> Unit
) {
    val pages = listOf(
        OnboardingPage(
            stepNumber = 1,
            titleRes = R.string.onboarding_title_1,
            descriptionRes = R.string.onboarding_desc_1
        ),
        OnboardingPage(
            stepNumber = 2,
            titleRes = R.string.onboarding_title_2,
            descriptionRes = R.string.onboarding_desc_2
        ),
        OnboardingPage(
            stepNumber = 3,
            titleRes = R.string.onboarding_title_3,
            descriptionRes = R.string.onboarding_desc_3
        ),
        OnboardingPage(
            stepNumber = 4,
            titleRes = R.string.onboarding_title_4,
            descriptionRes = R.string.onboarding_desc_4
        )
    )

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()
    val isLastPage = pagerState.currentPage == pages.lastIndex

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Skip button at top (right in portrait, left in landscape)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(if (isLandscape) 12.dp else 16.dp),
                horizontalArrangement = if (isLandscape) Arrangement.Start else Arrangement.End
            ) {
                val skipAlpha by animateFloatAsState(
                    targetValue = if (isLastPage) 0f else 1f,
                    animationSpec = tween(300),
                    label = "skipAlpha"
                )
                TextButton(
                    onClick = onFinished,
                    enabled = !isLastPage,
                    modifier = Modifier.alpha(skipAlpha)
                ) {
                    Text(
                        text = stringResource(R.string.onboarding_skip),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Pager content
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { page ->
                OnboardingPageContent(
                    page = pages[page],
                    isCurrentPage = pagerState.currentPage == page,
                    isLandscape = isLandscape
                )
            }

            // Page indicators (always horizontal)
            PageIndicator(
                pageCount = pages.size,
                currentPage = pagerState.currentPage
            )

            // Padding between dots and button
            Spacer(modifier = Modifier.height(if (isLandscape) 20.dp else 32.dp))

            if (isLandscape) {
                // Landscape: Wider button at bottom center
                OnboardingButton(
                    isLastPage = isLastPage,
                    isLandscape = true,
                    onClick = {
                        if (isLastPage) {
                            onFinished()
                        } else {
                            scope.launch {
                                pagerState.animateScrollToPage(
                                    page = pagerState.currentPage + 1,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessLow
                                    )
                                )
                            }
                        }
                    }
                )
                
                Spacer(modifier = Modifier.height(20.dp))
            } else {
                // Portrait: Button at bottom
                OnboardingButton(
                    isLastPage = isLastPage,
                    isLandscape = false,
                    onClick = {
                        if (isLastPage) {
                            onFinished()
                        } else {
                            scope.launch {
                                pagerState.animateScrollToPage(
                                    page = pagerState.currentPage + 1,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessLow
                                    )
                                )
                            }
                        }
                    }
                )

                Spacer(modifier = Modifier.height(48.dp))
            }
        }
    }
}

/**
 * Content for each onboarding page.
 */
@Composable
private fun OnboardingPageContent(
    page: OnboardingPage,
    isCurrentPage: Boolean,
    isLandscape: Boolean
) {
    val stepScale = remember { Animatable(0.8f) }
    val stepAlpha = remember { Animatable(0f) }
    val textAlpha = remember { Animatable(0f) }
    val textOffset = remember { Animatable(30f) }

    LaunchedEffect(isCurrentPage) {
        if (isCurrentPage) {
            stepScale.snapTo(0.8f)
            stepAlpha.snapTo(0f)
            textAlpha.snapTo(0f)
            textOffset.snapTo(30f)

            launch { stepAlpha.animateTo(1f, tween(300)) }
            launch {
                stepScale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                )
            }

            delay(150)
            launch { textAlpha.animateTo(1f, tween(400)) }
            launch {
                textOffset.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            }
        }
    }

    // Adjust sizes for landscape - bigger text for readability
    val stepSize = if (isLandscape) 44.dp else 48.dp
    val stepFontSize = if (isLandscape) 18.sp else 20.sp
    val titleStyle = if (isLandscape) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.headlineMedium
    val descStyle = if (isLandscape) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.bodyLarge
    val horizontalPadding = if (isLandscape) 100.dp else 40.dp
    val spacerHeight = if (isLandscape) 20.dp else 32.dp

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = horizontalPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .scale(stepScale.value)
                .alpha(stepAlpha.value)
                .size(stepSize)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "${page.stepNumber}",
                fontSize = stepFontSize,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }

        Spacer(modifier = Modifier.height(spacerHeight))

        Text(
            text = stringResource(page.titleRes),
            style = titleStyle,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier
                .alpha(textAlpha.value)
                .graphicsLayer { translationY = textOffset.value }
        )

        Spacer(modifier = Modifier.height(if (isLandscape) 12.dp else 20.dp))

        Text(
            text = stringResource(page.descriptionRes),
            style = descStyle,
            textAlign = TextAlign.Center,
            lineHeight = if (isLandscape) 22.sp else 26.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .alpha(textAlpha.value)
                .graphicsLayer { translationY = textOffset.value }
        )
    }
}

/**
 * Horizontal page indicator dots.
 */
@Composable
private fun PageIndicator(
    pageCount: Int,
    currentPage: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        repeat(pageCount) { index ->
            val isActive = index == currentPage
            val width by animateFloatAsState(
                targetValue = if (isActive) 24f else 8f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                ),
                label = "indicatorWidth"
            )
            val alpha by animateFloatAsState(
                targetValue = if (isActive) 1f else 0.4f,
                animationSpec = tween(300),
                label = "indicatorAlpha"
            )

            Box(
                modifier = Modifier
                    .height(8.dp)
                    .width(width.dp)
                    .alpha(alpha)
                    .clip(RoundedCornerShape(4.dp))
                    .background(
                        if (isActive) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
            )
        }
    }
}

/**
 * Action button with pulse animation on last page.
 */
@Composable
private fun OnboardingButton(
    isLastPage: Boolean,
    isLandscape: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "buttonPulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    val buttonScale = if (isLastPage) pulseScale else 1f
    val buttonHeight = if (isLandscape) 48.dp else 56.dp

    Button(
        onClick = onClick,
        modifier = modifier
            .padding(horizontal = if (isLandscape) 60.dp else 40.dp)
            .fillMaxWidth()
            .height(buttonHeight)
            .scale(buttonScale),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        )
    ) {
        Text(
            text = stringResource(
                if (isLastPage) R.string.onboarding_get_started
                else R.string.onboarding_next
            ),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}
