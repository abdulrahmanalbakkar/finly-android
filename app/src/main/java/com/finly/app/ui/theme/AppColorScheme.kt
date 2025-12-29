package com.finly.app.ui.theme

/**
 * Available color schemes for the app theme.
 * 
 * Each color scheme has both light and dark mode variants defined in Color.kt.
 * The selected scheme is persisted in UserPreferences and applied app-wide.
 */
enum class AppColorScheme {
    GREEN,
    BLUE,
    PURPLE,
    ORANGE,
    RED,
    GREY;

    companion object {
        /**
         * Converts a string to AppColorScheme enum.
         * Defaults to GREEN if string is invalid.
         */
        fun fromString(value: String): AppColorScheme {
            return try {
                valueOf(value.uppercase())
            } catch (e: IllegalArgumentException) {
                GREEN
            }
        }
    }
}
