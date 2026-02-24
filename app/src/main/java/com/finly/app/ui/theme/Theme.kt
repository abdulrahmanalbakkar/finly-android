package com.finly.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density

// ============================================
// GREEN THEME COLOR SCHEMES
// ============================================

private val GreenDarkColorScheme = darkColorScheme(
    primary = GreenPrimaryDark,
    onPrimary = GreenOnPrimaryDark,
    primaryContainer = GreenPrimaryContainerDark,
    onPrimaryContainer = GreenOnPrimaryContainerDark,
    secondary = GreenSecondaryDark,
    onSecondary = GreenOnSecondaryDark,
    secondaryContainer = GreenSecondaryContainerDark,
    onSecondaryContainer = GreenOnSecondaryContainerDark,
    tertiary = GreenTertiaryDark,
    onTertiary = GreenOnTertiaryDark,
    tertiaryContainer = GreenTertiaryContainerDark,
    onTertiaryContainer = GreenOnTertiaryContainerDark,
    error = ErrorDark,
    onError = OnErrorDark,
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark,
    background = GreenSurfaceDark,
    onBackground = OnBackgroundDark,
    surface = GreenSurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = GreenSurfaceVariantDark,
    onSurfaceVariant = GreenOnSurfaceVariantDark,
    outline = GreenOutlineDark,
    surfaceContainerLowest = GreenSurfaceContainerLowestDark,
    surfaceContainerLow = GreenSurfaceContainerLowDark,
    surfaceContainer = GreenSurfaceContainerDark,
    surfaceContainerHigh = GreenSurfaceContainerHighDark,
    surfaceContainerHighest = GreenSurfaceContainerHighestDark
)

private val GreenLightColorScheme = lightColorScheme(
    primary = GreenPrimaryLight,
    onPrimary = GreenOnPrimaryLight,
    primaryContainer = GreenPrimaryContainerLight,
    onPrimaryContainer = GreenOnPrimaryContainerLight,
    secondary = GreenSecondaryLight,
    onSecondary = GreenOnSecondaryLight,
    secondaryContainer = GreenSecondaryContainerLight,
    onSecondaryContainer = GreenOnSecondaryContainerLight,
    tertiary = GreenTertiaryLight,
    onTertiary = GreenOnTertiaryLight,
    tertiaryContainer = GreenTertiaryContainerLight,
    onTertiaryContainer = GreenOnTertiaryContainerLight,
    error = ErrorLight,
    onError = OnErrorLight,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight,
    background = BackgroundLight,
    onBackground = OnBackgroundLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = GreenSurfaceVariantLight,
    onSurfaceVariant = GreenOnSurfaceVariantLight,
    outline = GreenOutlineLight,
    surfaceContainerLowest = GreenSurfaceContainerLowestLight,
    surfaceContainerLow = GreenSurfaceContainerLowLight,
    surfaceContainer = GreenSurfaceContainerLight,
    surfaceContainerHigh = GreenSurfaceContainerHighLight,
    surfaceContainerHighest = GreenSurfaceContainerHighestLight
)

// ============================================
// BLUE THEME COLOR SCHEMES
// ============================================

private val BlueDarkColorScheme = darkColorScheme(
    primary = BluePrimaryDark,
    onPrimary = BlueOnPrimaryDark,
    primaryContainer = BluePrimaryContainerDark,
    onPrimaryContainer = BlueOnPrimaryContainerDark,
    secondary = BlueSecondaryDark,
    onSecondary = BlueOnSecondaryDark,
    secondaryContainer = BlueSecondaryContainerDark,
    onSecondaryContainer = BlueOnSecondaryContainerDark,
    tertiary = BlueTertiaryDark,
    onTertiary = BlueOnTertiaryDark,
    tertiaryContainer = BlueTertiaryContainerDark,
    onTertiaryContainer = BlueOnTertiaryContainerDark,
    error = ErrorDark,
    onError = OnErrorDark,
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark,
    background = BlueSurfaceDark,
    onBackground = OnBackgroundDark,
    surface = BlueSurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = BlueSurfaceVariantDark,
    onSurfaceVariant = BlueOnSurfaceVariantDark,
    outline = BlueOutlineDark,
    surfaceContainerLowest = BlueSurfaceContainerLowestDark,
    surfaceContainerLow = BlueSurfaceContainerLowDark,
    surfaceContainer = BlueSurfaceContainerDark,
    surfaceContainerHigh = BlueSurfaceContainerHighDark,
    surfaceContainerHighest = BlueSurfaceContainerHighestDark
)

private val BlueLightColorScheme = lightColorScheme(
    primary = BluePrimaryLight,
    onPrimary = BlueOnPrimaryLight,
    primaryContainer = BluePrimaryContainerLight,
    onPrimaryContainer = BlueOnPrimaryContainerLight,
    secondary = BlueSecondaryLight,
    onSecondary = BlueOnSecondaryLight,
    secondaryContainer = BlueSecondaryContainerLight,
    onSecondaryContainer = BlueOnSecondaryContainerLight,
    tertiary = BlueTertiaryLight,
    onTertiary = BlueOnTertiaryLight,
    tertiaryContainer = BlueTertiaryContainerLight,
    onTertiaryContainer = BlueOnTertiaryContainerLight,
    error = ErrorLight,
    onError = OnErrorLight,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight,
    background = BackgroundLight,
    onBackground = OnBackgroundLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = BlueSurfaceVariantLight,
    onSurfaceVariant = BlueOnSurfaceVariantLight,
    outline = BlueOutlineLight,
    surfaceContainerLowest = BlueSurfaceContainerLowestLight,
    surfaceContainerLow = BlueSurfaceContainerLowLight,
    surfaceContainer = BlueSurfaceContainerLight,
    surfaceContainerHigh = BlueSurfaceContainerHighLight,
    surfaceContainerHighest = BlueSurfaceContainerHighestLight
)

// ============================================
// PURPLE THEME COLOR SCHEMES
// ============================================

private val PurpleDarkColorScheme = darkColorScheme(
    primary = PurplePrimaryDark,
    onPrimary = PurpleOnPrimaryDark,
    primaryContainer = PurplePrimaryContainerDark,
    onPrimaryContainer = PurpleOnPrimaryContainerDark,
    secondary = PurpleSecondaryDark,
    onSecondary = PurpleOnSecondaryDark,
    secondaryContainer = PurpleSecondaryContainerDark,
    onSecondaryContainer = PurpleOnSecondaryContainerDark,
    tertiary = PurpleTertiaryDark,
    onTertiary = PurpleOnTertiaryDark,
    tertiaryContainer = PurpleTertiaryContainerDark,
    onTertiaryContainer = PurpleOnTertiaryContainerDark,
    error = ErrorDark,
    onError = OnErrorDark,
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark,
    background = PurpleSurfaceDark,
    onBackground = OnBackgroundDark,
    surface = PurpleSurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = PurpleSurfaceVariantDark,
    onSurfaceVariant = PurpleOnSurfaceVariantDark,
    outline = PurpleOutlineDark,
    surfaceContainerLowest = PurpleSurfaceContainerLowestDark,
    surfaceContainerLow = PurpleSurfaceContainerLowDark,
    surfaceContainer = PurpleSurfaceContainerDark,
    surfaceContainerHigh = PurpleSurfaceContainerHighDark,
    surfaceContainerHighest = PurpleSurfaceContainerHighestDark
)

private val PurpleLightColorScheme = lightColorScheme(
    primary = PurplePrimaryLight,
    onPrimary = PurpleOnPrimaryLight,
    primaryContainer = PurplePrimaryContainerLight,
    onPrimaryContainer = PurpleOnPrimaryContainerLight,
    secondary = PurpleSecondaryLight,
    onSecondary = PurpleOnSecondaryLight,
    secondaryContainer = PurpleSecondaryContainerLight,
    onSecondaryContainer = PurpleOnSecondaryContainerLight,
    tertiary = PurpleTertiaryLight,
    onTertiary = PurpleOnTertiaryLight,
    tertiaryContainer = PurpleTertiaryContainerLight,
    onTertiaryContainer = PurpleOnTertiaryContainerLight,
    error = ErrorLight,
    onError = OnErrorLight,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight,
    background = BackgroundLight,
    onBackground = OnBackgroundLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = PurpleSurfaceVariantLight,
    onSurfaceVariant = PurpleOnSurfaceVariantLight,
    outline = PurpleOutlineLight,
    surfaceContainerLowest = PurpleSurfaceContainerLowestLight,
    surfaceContainerLow = PurpleSurfaceContainerLowLight,
    surfaceContainer = PurpleSurfaceContainerLight,
    surfaceContainerHigh = PurpleSurfaceContainerHighLight,
    surfaceContainerHighest = PurpleSurfaceContainerHighestLight
)

// ============================================
// ORANGE THEME COLOR SCHEMES
// ============================================

private val OrangeDarkColorScheme = darkColorScheme(
    primary = OrangePrimaryDark,
    onPrimary = OrangeOnPrimaryDark,
    primaryContainer = OrangePrimaryContainerDark,
    onPrimaryContainer = OrangeOnPrimaryContainerDark,
    secondary = OrangeSecondaryDark,
    onSecondary = OrangeOnSecondaryDark,
    secondaryContainer = OrangeSecondaryContainerDark,
    onSecondaryContainer = OrangeOnSecondaryContainerDark,
    tertiary = OrangeTertiaryDark,
    onTertiary = OrangeOnTertiaryDark,
    tertiaryContainer = OrangeTertiaryContainerDark,
    onTertiaryContainer = OrangeOnTertiaryContainerDark,
    error = ErrorDark,
    onError = OnErrorDark,
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark,
    background = OrangeSurfaceDark,
    onBackground = OnBackgroundDark,
    surface = OrangeSurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = OrangeSurfaceVariantDark,
    onSurfaceVariant = OrangeOnSurfaceVariantDark,
    outline = OrangeOutlineDark,
    surfaceContainerLowest = OrangeSurfaceContainerLowestDark,
    surfaceContainerLow = OrangeSurfaceContainerLowDark,
    surfaceContainer = OrangeSurfaceContainerDark,
    surfaceContainerHigh = OrangeSurfaceContainerHighDark,
    surfaceContainerHighest = OrangeSurfaceContainerHighestDark
)

private val OrangeLightColorScheme = lightColorScheme(
    primary = OrangePrimaryLight,
    onPrimary = OrangeOnPrimaryLight,
    primaryContainer = OrangePrimaryContainerLight,
    onPrimaryContainer = OrangeOnPrimaryContainerLight,
    secondary = OrangeSecondaryLight,
    onSecondary = OrangeOnSecondaryLight,
    secondaryContainer = OrangeSecondaryContainerLight,
    onSecondaryContainer = OrangeOnSecondaryContainerLight,
    tertiary = OrangeTertiaryLight,
    onTertiary = OrangeOnTertiaryLight,
    tertiaryContainer = OrangeTertiaryContainerLight,
    onTertiaryContainer = OrangeOnTertiaryContainerLight,
    error = ErrorLight,
    onError = OnErrorLight,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight,
    background = BackgroundLight,
    onBackground = OnBackgroundLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = OrangeSurfaceVariantLight,
    onSurfaceVariant = OrangeOnSurfaceVariantLight,
    outline = OrangeOutlineLight,
    surfaceContainerLowest = OrangeSurfaceContainerLowestLight,
    surfaceContainerLow = OrangeSurfaceContainerLowLight,
    surfaceContainer = OrangeSurfaceContainerLight,
    surfaceContainerHigh = OrangeSurfaceContainerHighLight,
    surfaceContainerHighest = OrangeSurfaceContainerHighestLight
)

// ============================================
// RED THEME COLOR SCHEMES
// ============================================

private val RedDarkColorScheme = darkColorScheme(
    primary = RedPrimaryDark,
    onPrimary = RedOnPrimaryDark,
    primaryContainer = RedPrimaryContainerDark,
    onPrimaryContainer = RedOnPrimaryContainerDark,
    secondary = RedSecondaryDark,
    onSecondary = RedOnSecondaryDark,
    secondaryContainer = RedSecondaryContainerDark,
    onSecondaryContainer = RedOnSecondaryContainerDark,
    tertiary = RedTertiaryDark,
    onTertiary = RedOnTertiaryDark,
    tertiaryContainer = RedTertiaryContainerDark,
    onTertiaryContainer = RedOnTertiaryContainerDark,
    error = ErrorDark,
    onError = OnErrorDark,
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark,
    background = RedSurfaceDark,
    onBackground = OnBackgroundDark,
    surface = RedSurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = RedSurfaceVariantDark,
    onSurfaceVariant = RedOnSurfaceVariantDark,
    outline = RedOutlineDark,
    surfaceContainerLowest = RedSurfaceContainerLowestDark,
    surfaceContainerLow = RedSurfaceContainerLowDark,
    surfaceContainer = RedSurfaceContainerDark,
    surfaceContainerHigh = RedSurfaceContainerHighDark,
    surfaceContainerHighest = RedSurfaceContainerHighestDark
)

private val RedLightColorScheme = lightColorScheme(
    primary = RedPrimaryLight,
    onPrimary = RedOnPrimaryLight,
    primaryContainer = RedPrimaryContainerLight,
    onPrimaryContainer = RedOnPrimaryContainerLight,
    secondary = RedSecondaryLight,
    onSecondary = RedOnSecondaryLight,
    secondaryContainer = RedSecondaryContainerLight,
    onSecondaryContainer = RedOnSecondaryContainerLight,
    tertiary = RedTertiaryLight,
    onTertiary = RedOnTertiaryLight,
    tertiaryContainer = RedTertiaryContainerLight,
    onTertiaryContainer = RedOnTertiaryContainerLight,
    error = ErrorLight,
    onError = OnErrorLight,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight,
    background = BackgroundLight,
    onBackground = OnBackgroundLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = RedSurfaceVariantLight,
    onSurfaceVariant = RedOnSurfaceVariantLight,
    outline = RedOutlineLight,
    surfaceContainerLowest = RedSurfaceContainerLowestLight,
    surfaceContainerLow = RedSurfaceContainerLowLight,
    surfaceContainer = RedSurfaceContainerLight,
    surfaceContainerHigh = RedSurfaceContainerHighLight,
    surfaceContainerHighest = RedSurfaceContainerHighestLight
)


// ============================================
// GREY THEME COLOR SCHEMES
// ============================================

private val GreyDarkColorScheme = darkColorScheme(
    primary = GreyPrimaryDark,
    onPrimary = GreyOnPrimaryDark,
    primaryContainer = GreyPrimaryContainerDark,
    onPrimaryContainer = GreyOnPrimaryContainerDark,
    secondary = GreySecondaryDark,
    onSecondary = GreyOnSecondaryDark,
    secondaryContainer = GreySecondaryContainerDark,
    onSecondaryContainer = GreyOnSecondaryContainerDark,
    tertiary = GreyTertiaryDark,
    onTertiary = GreyOnTertiaryDark,
    tertiaryContainer = GreyTertiaryContainerDark,
    onTertiaryContainer = GreyOnTertiaryContainerDark,
    surfaceVariant = GreySurfaceVariantDark,
    onSurfaceVariant = GreyOnSurfaceVariantDark,
    outline = GreyOutlineDark,
)

private val GreyLightColorScheme = lightColorScheme(
    primary = GreyPrimaryLight,
    onPrimary = GreyOnPrimaryLight,
    primaryContainer = GreyPrimaryContainerLight,
    onPrimaryContainer = GreyOnPrimaryContainerLight,
    secondary = GreySecondaryLight,
    onSecondary = GreyOnSecondaryLight,
    secondaryContainer = GreySecondaryContainerLight,
    onSecondaryContainer = GreyOnSecondaryContainerLight,
    tertiary = GreyTertiaryLight,
    onTertiary = GreyOnTertiaryLight,
    tertiaryContainer = GreyTertiaryContainerLight,
    onTertiaryContainer = GreyOnTertiaryContainerLight,
    surfaceVariant = GreySurfaceVariantLight,
    onSurfaceVariant = GreyOnSurfaceVariantLight,
    outline = GreyOutlineLight,
)

@Composable
fun ProvideClampedDensity(content: @Composable () -> Unit) {
    val density = LocalDensity.current
    val context = LocalContext.current
    
    // 1. Clamp Font Scale
    val clampedFontScale = density.fontScale.coerceAtMost(1.3f)
    
    // 2. Clamp Display Size (Density)
    // The default density usually hovers around 2.0 to 3.5 on modern phones. 
    // Android's "Display Size" adds a multiplier to this. We want to clamp the effective multiplier 
    // so it doesn't exceed a certain threshold relative to the physical screen size.
    // An easier, more reliable way to clamp Display Size in Compose is to simply cap the overall density
    // or limit how large it can grow relative to the system's "base" density, but base is hard to read.
    // Instead, we can ensure the logical width (widthPixels / density) is never smaller than 320dp. 
    // The previous method used configuration.smallestScreenWidthDp which can be unreliable.
    // Let's use the actual DisplayMetrics width.
    val displayMetrics = context.resources.displayMetrics
    val screenWidthPx = displayMetrics.widthPixels.toFloat()
    
    val minSupportedDp = 320f
    
    // Calculate what the density *would* be if we forced the screen to be exactly minSupportedDp wide
    val maxAllowedDensity = screenWidthPx / minSupportedDp
    
    // Clamp the current density so it never exceeds the maxAllowedDensity
    val clampedDensity = density.density.coerceAtMost(maxAllowedDensity)

    CompositionLocalProvider(
        LocalDensity provides Density(
            density = clampedDensity,
            fontScale = clampedFontScale
        ),
        content = content
    )
}

@Composable
fun FinlyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    colorScheme: AppColorScheme = AppColorScheme.GREEN,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val selectedColorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        else -> {
            when (colorScheme) {
                AppColorScheme.GREEN -> if (darkTheme) GreenDarkColorScheme else GreenLightColorScheme
                AppColorScheme.BLUE -> if (darkTheme) BlueDarkColorScheme else BlueLightColorScheme
                AppColorScheme.PURPLE -> if (darkTheme) PurpleDarkColorScheme else PurpleLightColorScheme
                AppColorScheme.ORANGE -> if (darkTheme) OrangeDarkColorScheme else OrangeLightColorScheme
                AppColorScheme.RED -> if (darkTheme) RedDarkColorScheme else RedLightColorScheme
                AppColorScheme.GREY -> if (darkTheme) GreyDarkColorScheme else GreyLightColorScheme
            }
        }
    }

    ProvideClampedDensity {
        MaterialTheme(
            colorScheme = selectedColorScheme,
            typography = Typography,
            content = content
        )
    }
}