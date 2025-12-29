package com.finly.app.common

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Utility functions for date formatting throughout the app.
 *
 * Centralizes date formatting logic to ensure consistent
 * display across all screens.
 */
object DateUtils {
    
    /**
     * Formats a Unix timestamp into a human-readable date string.
     *
     * Uses the device's default locale for proper localization.
     *
     * @param timestamp Unix timestamp in milliseconds.
     * @return Formatted date string (e.g., "Dec 25, 2024").
     */
    fun formatDatePickerDate(timestamp: Long): String {
        val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }
}