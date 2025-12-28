package com.finly.app.ui.theme

import androidx.compose.ui.graphics.Color

// Brand Color: #00bf63
// This is a bright vibrant green. 
// For accessibility/readability on this background, we should use DARK text (e.g. #000000 or very dark green).

val GreenPrimaryLight = Color(0xFF00bf63) // New Brand Color
val GreenOnPrimaryLight = Color(0xFFFFFFFF) // White text as requested
val GreenPrimaryContainerLight = Color(0xFF76FF9F) // Lighter version for container
val GreenOnPrimaryContainerLight = Color(0xFF002114)

val GreenSecondaryLight = Color(0xFF406952) // Desaturated version of brand green
val GreenOnSecondaryLight = Color(0xFFFFFFFF)
val GreenSecondaryContainerLight = Color(0xFFC2E8D1)
val GreenOnSecondaryContainerLight = Color(0xFF002114)

val GreenTertiaryLight = Color(0xFF386658) // Deep tonal variant
val GreenOnTertiaryLight = Color(0xFFFFFFFF)
val GreenTertiaryContainerLight = Color(0xFFBBECE0)
val GreenOnTertiaryContainerLight = Color(0xFF002018)

val ErrorLight = Color(0xFFBA1A1A)
val OnErrorLight = Color(0xFFFFFFFF)
val ErrorContainerLight = Color(0xFFFFDAD6)
val OnErrorContainerLight = Color(0xFF410002)

// Semantic Transaction Colors
val IncomeGreen = GreenPrimaryLight // #00bf63
val ExpenseRed = ErrorLight // #BA1A1A

// Transaction Colors (Matching TransactionItem)
val TransactionIncomeColor = Color(0xFF4CAF50)
val TransactionExpenseColor = Color(0xFFE57373)

val BackgroundLight = Color(0xFFFFFFFF) // Pure White
val OnBackgroundLight = Color(0xFF191C1A)
val SurfaceLight = Color(0xFFFFFFFF) // Pure White
val OnSurfaceLight = Color(0xFF191C1A)

// Surface Containers (Light)
val SurfaceContainerLowestLight = Color(0xFFFFFFFF)
val SurfaceContainerLowLight = Color(0xFFF6F8F6)
val SurfaceContainerLight = Color(0xFFEFF1EF)
val SurfaceContainerHighLight = Color(0xFFE9EBE9)
val SurfaceContainerHighestLight = Color(0xFFE3E6E3)

// Dark Mode Primary/Secondary definitions
val GreenPrimaryDark = Color(0xFF00bf63) 
val GreenOnPrimaryDark = Color(0xFFFFFFFF)
val GreenPrimaryContainerDark = Color(0xFF005228)
val GreenOnPrimaryContainerDark = Color(0xFF76FF9F)

val GreenSecondaryDark = Color(0xFFA6CCB9)
val GreenOnSecondaryDark = Color(0xFF123726)
val GreenSecondaryContainerDark = Color(0xFF294F3C)
val GreenOnSecondaryContainerDark = Color(0xFFC2E8D1)

val GreenTertiaryDark = Color(0xFFA0D0C4)
val GreenOnTertiaryDark = Color(0xFF00372C)
val GreenTertiaryContainerDark = Color(0xFF204E42)
val GreenOnTertiaryContainerDark = Color(0xFFBBECE0)

// Adjusted Error Colors
val ErrorDark = Color(0xFFFFB4AB)
val OnErrorDark = Color(0xFF690005)
val ErrorContainerDark = Color(0xFF93000A)
val OnErrorContainerDark = Color(0xFFFFDAD6)

// Surface Variants
val GreenSurfaceVariantLight = Color(0xFFDCE5DD) 
val GreenOnSurfaceVariantLight = Color(0xFF404943)
val GreenOutlineLight = Color(0xFF707973)

val GreenSurfaceVariantDark = Color(0xFF404943)
val GreenOnSurfaceVariantDark = Color(0xFFC0C9C1)
val GreenOutlineDark = Color(0xFF8A938C)

val BackgroundDark = Color(0xFF121212) // Neutral Dark Grey
val OnBackgroundDark = Color(0xFFE1E3DF)
val SurfaceDark = Color(0xFF121212) // Neutral Dark Grey
val OnSurfaceDark = Color(0xFFE1E3DF)

// Surface Containers (Dark)
val SurfaceContainerLowestDark = Color(0xFF0C0F0E)
val SurfaceContainerLowDark = Color(0xFF191C1A)
val SurfaceContainerDark = Color(0xFF1D201E)
val SurfaceContainerHighDark = Color(0xFF282B29)
val SurfaceContainerHighestDark = Color(0xFF333633)