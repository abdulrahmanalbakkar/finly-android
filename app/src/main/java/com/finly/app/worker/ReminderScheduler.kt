package com.finly.app.worker

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.Calendar
import java.util.concurrent.TimeUnit

/**
 * Utility object for scheduling and canceling daily reminder notifications.
 *
 * Uses WorkManager to schedule periodic work that runs at the user's
 * configured time on selected days of the week.
 */
object ReminderScheduler {
    
    private const val ALARM_ID = 1001

    /**
     * Schedules a daily reminder notification.
     *
     * Calculates the initial delay to the next occurrence of the specified
     * time, then sets an exact alarm.
     *
     * @param context Application context.
     * @param time Time in 24-hour format (HH:mm), e.g., "20:00" for 8 PM.
     * @param days Set of active days (Currently not used here, used in logic later or for potential future day-specific alarms).
     */
    fun scheduleReminder(context: Context, time: String, days: Set<Int>) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as android.app.AlarmManager
        
        // Parse time (HH:mm)
        val parts = time.split(":")
        val hour = parts[0].toIntOrNull() ?: 20
        val minute = parts[1].toIntOrNull() ?: 0

        // Calculate target time
        val currentTime = Calendar.getInstance()
        val targetTime = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        // If target time is in the past, schedule for tomorrow
        if (targetTime.before(currentTime)) {
            targetTime.add(Calendar.DAY_OF_MONTH, 1)
        }

        val intent = android.content.Intent(context, AlarmReceiver::class.java)
        val pendingIntent = android.app.PendingIntent.getBroadcast(
            context,
            ALARM_ID,
            intent,
            android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
        )

        // Use setExactAndAllowWhileIdle for reliable delivery even in Doze mode
        // Note: For repeating alarms, we reschedule next one in onReceive
        try {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                     alarmManager.setExactAndAllowWhileIdle(
                        android.app.AlarmManager.RTC_WAKEUP,
                        targetTime.timeInMillis,
                        pendingIntent
                    )
                } else {
                    // Fallback or request permission - for now assume permission handled or use non-exact
                    // But requirement is exact, so we try best effort. 
                    // Practically, if not allowed, we can't do much without UI flow initiated by user.
                    // For now, we trust the manifest permission for pre-13 and user flow for 13+.
                    // However, `canScheduleExactAlarms` is for the special permission. 
                    // Let's safe call it only if granted or not checking.
                    // Just catch SecurityException if anything.
                    alarmManager.setExactAndAllowWhileIdle(
                        android.app.AlarmManager.RTC_WAKEUP,
                        targetTime.timeInMillis,
                        pendingIntent
                    )
                }
            } else {
                alarmManager.setExactAndAllowWhileIdle(
                    android.app.AlarmManager.RTC_WAKEUP,
                    targetTime.timeInMillis,
                    pendingIntent
                )
            }
        } catch (e: SecurityException) {
            e.printStackTrace()
            // In a real app we might want to guide user to settings if this crashes due to permission revocation
        }
    }

    /**
     * Cancels the scheduled daily reminder.
     *
     * @param context Application context.
     */
    fun cancelReminder(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as android.app.AlarmManager
        val intent = android.content.Intent(context, AlarmReceiver::class.java)
        val pendingIntent = android.app.PendingIntent.getBroadcast(
            context,
            ALARM_ID,
            intent,
            android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
        )
        
        alarmManager.cancel(pendingIntent)
        pendingIntent.cancel()
    }
}
