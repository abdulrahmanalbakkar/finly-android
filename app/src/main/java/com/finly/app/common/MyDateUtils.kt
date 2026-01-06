package com.finly.app.common

import android.content.Context
import android.text.format.DateFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Utility functions for date and time formatting throughout the app.
 *
 * Centralizes formatting logic to ensure consistent
 * display across all screens.
 */
object MyDateUtils {
    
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
    
    /**
     * Formats hour and minute into a human-readable time string.
     *
     * Uses the device's preferred time format (12h or 24h).
     *
     * @param hour Hour (0-23)
     * @param minute Minute (0-59)
     * @param context Context for accessing device time format preference
     * @return Formatted time string (e.g., "3:30 PM" or "15:30")
     */
    fun formatTime(hour: Int, minute: Int, context: Context): String {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
        }
        return DateFormat.getTimeFormat(context).format(calendar.time)
    }


    /**
     * returns current date for backup file name
     * format: yyyy_MM_dd_HH_mm_ss
     */
    fun getBackupDate(): String {
        val sdf = SimpleDateFormat("yyyy_MM_dd_HH_mm_ss", Locale.US)
        return sdf.format(Date())
    }
}