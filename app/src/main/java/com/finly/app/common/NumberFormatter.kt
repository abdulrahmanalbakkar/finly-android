package com.finly.app.common

import java.text.NumberFormat
import java.util.Locale

/**
 * Utility for formatting numbers with locale-aware digit display.
 *
 * For Arabic locales, this ensures numbers are displayed using
 * Eastern Arabic numerals (٠١٢٣٤٥٦٧٨٩) consistently across the app.
 */
object NumberFormatter {

    /**
     * Formats an integer number according to the current locale.
     *
     * For Arabic locales, returns Eastern Arabic numerals (٠١٢٣...).
     * For other locales, returns Western Arabic numerals (0123...).
     *
     * @param number The integer to format.
     * @return Locale-formatted number string.
     */
    fun formatInt(number: Int): String {
        return NumberFormat.getNumberInstance(Locale.getDefault()).apply {
            maximumFractionDigits = 0
            isGroupingUsed = false
        }.format(number)
    }

    /**
     * Formats an integer with zero-padding to a specified width.
     *
     * For Arabic locales, returns Eastern Arabic numerals with padding.
     * Example: formatIntWithPadding(5, 2) returns "٠٥" in Arabic, "05" in English.
     *
     * @param number The integer to format.
     * @param width The minimum width (pads with zeros if shorter).
     * @return Locale-formatted number string with zero-padding.
     */
    fun formatIntWithPadding(number: Int, width: Int): String {
        val formatted = formatInt(number)
        // For Arabic, we need to handle padding with Eastern Arabic zero
        val locale = Locale.getDefault()
        return if (locale.language == "ar") {
            // Eastern Arabic zero is '٠'
            val easternZero = '٠'
            val paddingNeeded = width - formatted.length
            if (paddingNeeded > 0) {
                easternZero.toString().repeat(paddingNeeded) + formatted
            } else {
                formatted
            }
        } else {
            number.toString().padStart(width, '0')
        }
    }

    /**
     * Formats a long number according to the current locale.
     *
     * @param number The long to format.
     * @return Locale-formatted number string.
     */
    fun formatLong(number: Long): String {
        return NumberFormat.getNumberInstance(Locale.getDefault()).apply {
            maximumFractionDigits = 0
            isGroupingUsed = false
        }.format(number)
    }
}
