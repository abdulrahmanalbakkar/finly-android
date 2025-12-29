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
val GreenOnPrimaryDark = Color(0xFF002114)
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

// ============================================
// BLUE THEME COLORS
// ============================================

// Blue Light Mode
val BluePrimaryLight = Color(0xFF0D47A1) // Deep Blue
val BlueOnPrimaryLight = Color(0xFFFFFFFF)
val BluePrimaryContainerLight = Color(0xFFBBDEFB)
val BlueOnPrimaryContainerLight = Color(0xFF001D35)

val BlueSecondaryLight = Color(0xFF1976D2)
val BlueOnSecondaryLight = Color(0xFFFFFFFF)
val BlueSecondaryContainerLight = Color(0xFFE3F2FD)
val BlueOnSecondaryContainerLight = Color(0xFF001D35)

val BlueTertiaryLight = Color(0xFF0277BD)
val BlueOnTertiaryLight = Color(0xFFFFFFFF)
val BlueTertiaryContainerLight = Color(0xFFB3E5FC)
val BlueOnTertiaryContainerLight = Color(0xFF001D35)

val BlueSurfaceVariantLight = Color(0xFFE1E8F0)
val BlueOnSurfaceVariantLight = Color(0xFF424F5E)
val BlueOutlineLight = Color(0xFF72787F)

// Blue Dark Mode
val BluePrimaryDark = Color(0xFF64B5F6) // Lighter Blue for dark mode
val BlueOnPrimaryDark = Color(0xFF003258)
val BluePrimaryContainerDark = Color(0xFF004A77)
val BlueOnPrimaryContainerDark = Color(0xFFBBDEFB)

val BlueSecondaryDark = Color(0xFF90CAF9)
val BlueOnSecondaryDark = Color(0xFF003258)
val BlueSecondaryContainerDark = Color(0xFF004A77)
val BlueOnSecondaryContainerDark = Color(0xFFE3F2FD)

val BlueTertiaryDark = Color(0xFF81D4FA)
val BlueOnTertiaryDark = Color(0xFF003258)
val BlueTertiaryContainerDark = Color(0xFF004A77)
val BlueOnTertiaryContainerDark = Color(0xFFB3E5FC)

val BlueSurfaceVariantDark = Color(0xFF424F5E)
val BlueOnSurfaceVariantDark = Color(0xFFC1C7CF)
val BlueOutlineDark = Color(0xFF8B9199)

// ============================================
// PURPLE THEME COLORS
// ============================================

// Purple Light Mode
val PurplePrimaryLight = Color(0xFF6A1B9A) // Deep Purple
val PurpleOnPrimaryLight = Color(0xFFFFFFFF)
val PurplePrimaryContainerLight = Color(0xFFE1BEE7)
val PurpleOnPrimaryContainerLight = Color(0xFF38006B)

val PurpleSecondaryLight = Color(0xFF8E24AA)
val PurpleOnSecondaryLight = Color(0xFFFFFFFF)
val PurpleSecondaryContainerLight = Color(0xFFF3E5F5)
val PurpleOnSecondaryContainerLight = Color(0xFF38006B)

val PurpleTertiaryLight = Color(0xFF7B1FA2)
val PurpleOnTertiaryLight = Color(0xFFFFFFFF)
val PurpleTertiaryContainerLight = Color(0xFFEA80FC)
val PurpleOnTertiaryContainerLight = Color(0xFF38006B)

val PurpleSurfaceVariantLight = Color(0xFFE8DEF8)
val PurpleOnSurfaceVariantLight = Color(0xFF49454F)
val PurpleOutlineLight = Color(0xFF79747E)

// Purple Dark Mode
val PurplePrimaryDark = Color(0xFFCE93D8) // Lighter Purple for dark mode
val PurpleOnPrimaryDark = Color(0xFF38006B)
val PurplePrimaryContainerDark = Color(0xFF5E008C)
val PurpleOnPrimaryContainerDark = Color(0xFFE1BEE7)

val PurpleSecondaryDark = Color(0xFFBA68C8)
val PurpleOnSecondaryDark = Color(0xFF38006B)
val PurpleSecondaryContainerDark = Color(0xFF5E008C)
val PurpleOnSecondaryContainerDark = Color(0xFFF3E5F5)

val PurpleTertiaryDark = Color(0xFFAB47BC)
val PurpleOnTertiaryDark = Color(0xFF38006B)
val PurpleTertiaryContainerDark = Color(0xFF5E008C)
val PurpleOnTertiaryContainerDark = Color(0xFFEA80FC)

val PurpleSurfaceVariantDark = Color(0xFF49454F)
val PurpleOnSurfaceVariantDark = Color(0xFFCAC4D0)
val PurpleOutlineDark = Color(0xFF938F99)

// ============================================
// ORANGE THEME COLORS
// ============================================

// Orange Light Mode
val OrangePrimaryLight = Color(0xFFE65100) // Deep Orange
val OrangeOnPrimaryLight = Color(0xFFFFFFFF)
val OrangePrimaryContainerLight = Color(0xFFFFE0B2)
val OrangeOnPrimaryContainerLight = Color(0xFF4E2600)

val OrangeSecondaryLight = Color(0xFFFF6F00)
val OrangeOnSecondaryLight = Color(0xFFFFFFFF)
val OrangeSecondaryContainerLight = Color(0xFFFFF3E0)
val OrangeOnSecondaryContainerLight = Color(0xFF4E2600)

val OrangeTertiaryLight = Color(0xFFF57C00)
val OrangeOnTertiaryLight = Color(0xFFFFFFFF)
val OrangeTertiaryContainerLight = Color(0xFFFFCCBC)
val OrangeOnTertiaryContainerLight = Color(0xFF4E2600)

val OrangeSurfaceVariantLight = Color(0xFFFBE9E7)
val OrangeOnSurfaceVariantLight = Color(0xFF534341)
val OrangeOutlineLight = Color(0xFF857371)

// Orange Dark Mode
val OrangePrimaryDark = Color(0xFFFFB74D) // Lighter Orange for dark mode
val OrangeOnPrimaryDark = Color(0xFF4E2600)
val OrangePrimaryContainerDark = Color(0xFF7C3700)
val OrangeOnPrimaryContainerDark = Color(0xFFFFE0B2)

val OrangeSecondaryDark = Color(0xFFFFCC80)
val OrangeOnSecondaryDark = Color(0xFF4E2600)
val OrangeSecondaryContainerDark = Color(0xFF7C3700)
val OrangeOnSecondaryContainerDark = Color(0xFFFFF3E0)

val OrangeTertiaryDark = Color(0xFFFFAB91)
val OrangeOnTertiaryDark = Color(0xFF4E2600)
val OrangeTertiaryContainerDark = Color(0xFF7C3700)
val OrangeOnTertiaryContainerDark = Color(0xFFFFCCBC)

val OrangeSurfaceVariantDark = Color(0xFF534341)
val OrangeOnSurfaceVariantDark = Color(0xFFD8C2BF)
val OrangeOutlineDark = Color(0xFFA08C89)

// ============================================
// RED THEME COLORS
// ============================================

// Red Light Mode
val RedPrimaryLight = Color(0xFFC62828) // Deep Red
val RedOnPrimaryLight = Color(0xFFFFFFFF)
val RedPrimaryContainerLight = Color(0xFFFFCDD2)
val RedOnPrimaryContainerLight = Color(0xFF410002)

val RedSecondaryLight = Color(0xFFD32F2F)
val RedOnSecondaryLight = Color(0xFFFFFFFF)
val RedSecondaryContainerLight = Color(0xFFFFEBEE)
val RedOnSecondaryContainerLight = Color(0xFF410002)

val RedTertiaryLight = Color(0xFFE53935)
val RedOnTertiaryLight = Color(0xFFFFFFFF)
val RedTertiaryContainerLight = Color(0xFFFFCDD2)
val RedOnTertiaryContainerLight = Color(0xFF410002)

val RedSurfaceVariantLight = Color(0xFFF2DFE0)
val RedOnSurfaceVariantLight = Color(0xFF534343)
val RedOutlineLight = Color(0xFF857373)

// Red Dark Mode
val RedPrimaryDark = Color(0xFFEF9A9A) // Lighter Red for dark mode
val RedOnPrimaryDark = Color(0xFF690005)
val RedPrimaryContainerDark = Color(0xFF93000A)
val RedOnPrimaryContainerDark = Color(0xFFFFCDD2)

val RedSecondaryDark = Color(0xFFE57373)
val RedOnSecondaryDark = Color(0xFF690005)
val RedSecondaryContainerDark = Color(0xFF93000A)
val RedOnSecondaryContainerDark = Color(0xFFFFEBEE)

val RedTertiaryDark = Color(0xFFEF5350)
val RedOnTertiaryDark = Color(0xFF690005)
val RedTertiaryContainerDark = Color(0xFF93000A)
val RedOnTertiaryContainerDark = Color(0xFFFFCDD2)

val RedSurfaceVariantDark = Color(0xFF534343)
val RedOnSurfaceVariantDark = Color(0xFFD7C1C1)
val RedOutlineDark = Color(0xFFA08C8C)

// Grey / Monochrome Theme
val GreyPrimaryLight = Color(0xFF616161)
val GreyOnPrimaryLight = Color(0xFFFFFFFF)
val GreyPrimaryContainerLight = Color(0xFFE0E0E0)
val GreyOnPrimaryContainerLight = Color(0xFF212121)
val GreySecondaryLight = Color(0xFF757575)
val GreyOnSecondaryLight = Color(0xFFFFFFFF)
val GreySecondaryContainerLight = Color(0xFFE0E0E0)
val GreyOnSecondaryContainerLight = Color(0xFF424242)
val GreyTertiaryLight = Color(0xFF9E9E9E)
val GreyOnTertiaryLight = Color(0xFF000000)
val GreyTertiaryContainerLight = Color(0xFFF5F5F5)
val GreyOnTertiaryContainerLight = Color(0xFF616161)
val GreySurfaceVariantLight = Color(0xFFE0E0E0)
val GreyOnSurfaceVariantLight = Color(0xFF424242)
val GreyOutlineLight = Color(0xFF757575)

val GreyPrimaryDark = Color(0xFFEEEEEE)
val GreyOnPrimaryDark = Color(0xFF212121)
val GreyPrimaryContainerDark = Color(0xFF616161)
val GreyOnPrimaryContainerDark = Color(0xFFE0E0E0)
val GreySecondaryDark = Color(0xFFBDBDBD)
val GreyOnSecondaryDark = Color(0xFF424242)
val GreySecondaryContainerDark = Color(0xFF424242)
val GreyOnSecondaryContainerDark = Color(0xFFBDBDBD)
val GreyTertiaryDark = Color(0xFFE0E0E0)
val GreyOnTertiaryDark = Color(0xFF212121)
val GreyTertiaryContainerDark = Color(0xFF616161)
val GreyOnTertiaryContainerDark = Color(0xFFEEEEEE)
val GreySurfaceVariantDark = Color(0xFF424242)
val GreyOnSurfaceVariantDark = Color(0xFFBDBDBD)
val GreyOutlineDark = Color(0xFF9E9E9E)

// ============================================
// THEME-SPECIFIC SURFACES
// ============================================

// --- GREEN SURFACES ---
val GreenSurfaceLight = Color(0xFFF6FBF7)
val GreenSurfaceContainerLowestLight = Color(0xFFFFFFFF)
val GreenSurfaceContainerLowLight = Color(0xFFF0F5F1)
val GreenSurfaceContainerLight = Color(0xFFEAF1EB)
val GreenSurfaceContainerHighLight = Color(0xFFE5EBE6)
val GreenSurfaceContainerHighestLight = Color(0xFFDFE6E1)

val GreenSurfaceDark = Color(0xFF0F1511)
val GreenSurfaceContainerLowestDark = Color(0xFF0A0F0B)
val GreenSurfaceContainerLowDark = Color(0xFF171D19)
val GreenSurfaceContainerDark = Color(0xFF1B211D)
val GreenSurfaceContainerHighDark = Color(0xFF252B27)
val GreenSurfaceContainerHighestDark = Color(0xFF303632)

// --- BLUE SURFACES ---
val BlueSurfaceLight = Color(0xFFF6FBFF)
val BlueSurfaceContainerLowestLight = Color(0xFFFFFFFF)
val BlueSurfaceContainerLowLight = Color(0xFFF1F5FA)
val BlueSurfaceContainerLight = Color(0xFFEBF0F5)
val BlueSurfaceContainerHighLight = Color(0xFFE5EBF0)
val BlueSurfaceContainerHighestLight = Color(0xFFDFE5EB)

val BlueSurfaceDark = Color(0xFF0F1115)
val BlueSurfaceContainerLowestDark = Color(0xFF0B0C0F)
val BlueSurfaceContainerLowDark = Color(0xFF17191D)
val BlueSurfaceContainerDark = Color(0xFF1B1D21)
val BlueSurfaceContainerHighDark = Color(0xFF25272B)
val BlueSurfaceContainerHighestDark = Color(0xFF303236)

// --- PURPLE SURFACES ---
val PurpleSurfaceLight = Color(0xFFFCF6FF)
val PurpleSurfaceContainerLowestLight = Color(0xFFFFFFFF)
val PurpleSurfaceContainerLowLight = Color(0xFFF8F0FA)
val PurpleSurfaceContainerLight = Color(0xFFF2EAF5)
val PurpleSurfaceContainerHighLight = Color(0xFFECE5F0)
val PurpleSurfaceContainerHighestLight = Color(0xFFE7DFEB)

val PurpleSurfaceDark = Color(0xFF141015)
val PurpleSurfaceContainerLowestDark = Color(0xFF0E0B0F)
val PurpleSurfaceContainerLowDark = Color(0xFF1C181D)
val PurpleSurfaceContainerDark = Color(0xFF201C21)
val PurpleSurfaceContainerHighDark = Color(0xFF2B2630)
val PurpleSurfaceContainerHighestDark = Color(0xFF36313B)

// --- ORANGE SURFACES ---
val OrangeSurfaceLight = Color(0xFFFFF8F5)
val OrangeSurfaceContainerLowestLight = Color(0xFFFFFFFF)
val OrangeSurfaceContainerLowLight = Color(0xFFFFF1EB)
val OrangeSurfaceContainerLight = Color(0xFFFCEBE5)
val OrangeSurfaceContainerHighLight = Color(0xFFF7E6E0)
val OrangeSurfaceContainerHighestLight = Color(0xFFF2E0DB)

val OrangeSurfaceDark = Color(0xFF161210)
val OrangeSurfaceContainerLowestDark = Color(0xFF110D0B)
val OrangeSurfaceContainerLowDark = Color(0xFF1E1A18)
val OrangeSurfaceContainerDark = Color(0xFF231E1C)
val OrangeSurfaceContainerHighDark = Color(0xFF2D2826)
val OrangeSurfaceContainerHighestDark = Color(0xFF393331)

// --- RED SURFACES ---
val RedSurfaceLight = Color(0xFFFFF8F7)
val RedSurfaceContainerLowestLight = Color(0xFFFFFFFF)
val RedSurfaceContainerLowLight = Color(0xFFFFF1F0)
val RedSurfaceContainerLight = Color(0xFFFCEBEA)
val RedSurfaceContainerHighLight = Color(0xFFF7E6E5)
val RedSurfaceContainerHighestLight = Color(0xFFF2E0DF)

val RedSurfaceDark = Color(0xFF161111)
val RedSurfaceContainerLowestDark = Color(0xFF110C0C)
val RedSurfaceContainerLowDark = Color(0xFF1E1919)
val RedSurfaceContainerDark = Color(0xFF231D1D)
val RedSurfaceContainerHighDark = Color(0xFF2D2727)
val RedSurfaceContainerHighestDark = Color(0xFF383232)