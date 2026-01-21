package com.finly.app.domain.model

/**
 * Defines the type of pay period cycle.
 *
 * - [WEEKLY]: 7-day periods starting on a configured day of the week.
 * - [BIWEEKLY]: 14-day periods calculated from an anchor date.
 * - [MONTHLY]: Calendar month periods starting on a configured day.
 */
enum class PeriodType {
    WEEKLY,
    MONTHLY,
    CUSTOM
}

/**
 * Represents the user's selected viewing period for transactions and balance.
 *
 * Used to filter what data is displayed on the home screen.
 */
sealed class PeriodSelection {
    /** 
     * A specific period with an offset from the current period.
     * offset: 0 = current, -1 = previous, -2 = 2 periods ago, 1 = next period, etc.
     */
    data class SpecificPeriod(val offset: Int = 0) : PeriodSelection()
    
    /** Show all transactions regardless of date. */
    object AllTime : PeriodSelection()
    
    /** A custom date range selected by the user. */
    data class CustomRange(val start: Long, val end: Long) : PeriodSelection()
}
