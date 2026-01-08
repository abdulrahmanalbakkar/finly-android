package com.finly.app.common

import android.content.Context
import android.os.Build
import android.text.format.DateFormat
import androidx.annotation.RequiresApi
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Utility functions for date and time formatting throughout the app.
 *
 * Centralizes formatting logic to ensure consistent
 * display across all screens.
 */
object MyDateUtils {

    /**
     * Formats a Unix timestamp into a human-readable date string.
     * Uses ICU's "getBestDateTimePattern" to ensure proper rendering in
     * RTL languages like Arabic and LTR languages like English.
     */
    fun formatDatePickerDate(timestamp: Long): String {
        val locale = Locale.getDefault()

        // "yMMMd" is a skeleton representing Year, Abbreviated Month, and Day.
        // The system will rearrange these correctly based on the locale.
        val skeleton = "yMMMd"
        val bestPattern = DateFormat.getBestDateTimePattern(locale, skeleton)

        val sdf = SimpleDateFormat(bestPattern, locale)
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