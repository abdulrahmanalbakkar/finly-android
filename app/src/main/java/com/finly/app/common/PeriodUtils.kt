package com.finly.app.common

import android.text.format.DateFormat
import com.finly.app.domain.model.PeriodType
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

/**
 * Utility object for calculating pay period boundaries and labels.
 */
object PeriodUtils {

    /**
     * Calculates the start and end timestamps for a period.
     *
     * @param periodType The type of period (WEEKLY, MONTHLY, CUSTOM).
     * @param periodStartDayOfMonth For MONTHLY: day of month (1-28).
     * @param periodStartDayOfWeek For WEEKLY: day of week (1=Mon, 7=Sun).
     * @param periodLength For CUSTOM: length of the period in days.
     * @param periodAnchorDate For CUSTOM: reference anchor date timestamp.
     * @param offset Period offset: 0 = current, -1 = previous, 1 = next, etc.
     * @return Pair(startMillis, endMillis) representing the period boundaries.
     */
    fun calculatePeriodBoundaries(
        periodType: PeriodType,
        periodStartDayOfMonth: Int = 1,
        periodStartDayOfWeek: Int = 1,
        periodLength: Int = 14,
        periodAnchorDate: Long? = null,
        offset: Int = 0
    ): Pair<Long, Long> {
        return when (periodType) {
            PeriodType.WEEKLY -> calculateWeeklyPeriod(periodStartDayOfWeek, offset)
            PeriodType.MONTHLY -> calculateMonthlyPeriod(periodStartDayOfMonth, offset)
            PeriodType.CUSTOM -> calculateCustomPeriod(periodLength, periodAnchorDate, offset)
        }
    }

    /**
     * Returns a user-friendly label for the period.
     * e.g., "January", "Jan 1-14", "Dec 15 - Jan 14"
     */
    fun getPeriodLabel(
        periodType: PeriodType,
        start: Long,
        end: Long
    ): String {
        val locale = Locale.getDefault()
        val startCal = Calendar.getInstance().apply { timeInMillis = start }
        val endCal = Calendar.getInstance().apply { timeInMillis = end }

        return when (periodType) {
            PeriodType.MONTHLY -> {
                // For monthly periods, use full month name with ICU pattern
                val pattern = DateFormat.getBestDateTimePattern(locale, "MMMM")
                val monthFormat = SimpleDateFormat(pattern, locale)
                monthFormat.format(startCal.time)
            }
            PeriodType.WEEKLY, PeriodType.CUSTOM -> {
                val startMonth = startCal.get(Calendar.MONTH)
                val endMonth = endCal.get(Calendar.MONTH)
                val startDay = startCal.get(Calendar.DAY_OF_MONTH)
                val endDay = endCal.get(Calendar.DAY_OF_MONTH)

                if (startMonth == endMonth) {
                    // Same month: Use ICU pattern for "MMM d"
                    val pattern = DateFormat.getBestDateTimePattern(locale, "MMMd")
                    val format = SimpleDateFormat(pattern, locale)
                    val formattedStart = format.format(startCal.time)
                    // Append end day manually to create range
                    "$formattedStart-$endDay"
                } else {
                    // Different months: Format each date separately
                    val pattern = DateFormat.getBestDateTimePattern(locale, "MMMd")
                    val format = SimpleDateFormat(pattern, locale)
                    "${format.format(startCal.time)} - ${format.format(endCal.time)}"
                }
            }
        }
    }

    /**
     * Formats a period as a date range string.
     * e.g., "Jan 1 - Jan 31, 2026"
     * Uses ICU patterns to ensure proper localization for regional Arabic variants.
     */
    fun formatPeriodRange(start: Long, end: Long): String {
        val locale = Locale.getDefault()
        val startCal = Calendar.getInstance().apply { timeInMillis = start }
        val endCal = Calendar.getInstance().apply { timeInMillis = end }

        val startYear = startCal.get(Calendar.YEAR)
        val endYear = endCal.get(Calendar.YEAR)

        // Use ICU pattern for "MMM d, y" format
        val pattern = DateFormat.getBestDateTimePattern(locale, "yMMMd")
        val format = SimpleDateFormat(pattern, locale)

        return if (startYear == endYear) {
            // Same year: show range with year at the end
            val startStr = format.format(startCal.time)
            val endStr = format.format(endCal.time)
            "$startStr - $endStr"
        } else {
            // Different years: show full dates
            "${format.format(startCal.time)} - ${format.format(endCal.time)}"
        }
    }

    private fun calculateMonthlyPeriod(startDay: Int, offset: Int): Pair<Long, Long> {
        val now = Calendar.getInstance()
        val currentDay = now.get(Calendar.DAY_OF_MONTH)

        // Determine which period we're in
        val periodStart = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)

            // If current day is before start day, we're in the previous month's period
            if (currentDay < startDay) {
                add(Calendar.MONTH, -1)
            }

            // Set to start day, handling months with fewer days
            val maxDay = getActualMaximum(Calendar.DAY_OF_MONTH)
            set(Calendar.DAY_OF_MONTH, minOf(startDay, maxDay))

            // Apply offset
            add(Calendar.MONTH, offset)
        }

        val periodEnd = Calendar.getInstance().apply {
            timeInMillis = periodStart.timeInMillis
            add(Calendar.MONTH, 1)
            add(Calendar.DAY_OF_MONTH, -1)
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }

        return periodStart.timeInMillis to periodEnd.timeInMillis
    }

    private fun calculateWeeklyPeriod(startDayOfWeek: Int, offset: Int): Pair<Long, Long> {
        // Convert our 1=Mon format to Calendar format (Calendar.MONDAY = 2)
        val calendarStartDay = if (startDayOfWeek == 7) Calendar.SUNDAY else startDayOfWeek + 1

        val periodStart = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)

            // Go back to the start day of current week
            while (get(Calendar.DAY_OF_WEEK) != calendarStartDay) {
                add(Calendar.DAY_OF_MONTH, -1)
            }

            // Apply offset (each offset = 7 days)
            add(Calendar.WEEK_OF_YEAR, offset)
        }

        val periodEnd = Calendar.getInstance().apply {
            timeInMillis = periodStart.timeInMillis
            add(Calendar.DAY_OF_MONTH, 6)
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }

        return periodStart.timeInMillis to periodEnd.timeInMillis
    }

    private fun calculateCustomPeriod(periodLength: Int, anchorDate: Long?, offset: Int): Pair<Long, Long> {
        // If no anchor date set, use a default (first day of current year)
        val anchor = if (anchorDate != null) {
            Calendar.getInstance().apply {
                timeInMillis = anchorDate
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
        } else {
            Calendar.getInstance().apply {
                set(Calendar.DAY_OF_YEAR, 1)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
        }

        val now = Calendar.getInstance()
        val anchorMillis = anchor.timeInMillis
        val nowMillis = now.timeInMillis

        // Calculate how many periods have passed since anchor
        val millisPerDay = 24L * 60 * 60 * 1000
        val daysSinceAnchor = ((nowMillis - anchorMillis) / millisPerDay).toLong()
        
        // Ensure strictly positive division for days calculation to avoid off-by-one errors with negative diffs
        // (Though anchor default is usually past or present, handling negatives for future anchors if any)
        
        val periodsSinceAnchor = (daysSinceAnchor / periodLength).toInt()

        val periodStart = Calendar.getInstance().apply {
            timeInMillis = anchorMillis
            add(Calendar.DAY_OF_MONTH, (periodsSinceAnchor + offset) * periodLength)
        }

        val periodEnd = Calendar.getInstance().apply {
            timeInMillis = periodStart.timeInMillis
            add(Calendar.DAY_OF_MONTH, periodLength - 1)
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }

        return periodStart.timeInMillis to periodEnd.timeInMillis
    }
}
