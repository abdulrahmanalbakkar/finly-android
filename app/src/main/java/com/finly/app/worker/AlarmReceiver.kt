package com.finly.app.worker

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.finly.app.common.NotificationHelper
import com.finly.app.data.dataStore
import com.finly.app.data.dataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

import java.util.Calendar

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        
        // Use GlobalScope to launch coroutine for async work
        // Using fully qualified name to avoid ambiguity if any
        kotlinx.coroutines.GlobalScope.launch {
            try {
                // Manually instantiate repository
                val prefsRepository = com.finly.app.data.repository.UserPreferencesRepositoryImpl(context.dataStore)
                val prefs = prefsRepository.getUserPreferences().first()
                
                // 1. Check if we should show notification today
                if (prefs.reminderEnabled) {
                    val calendar = Calendar.getInstance()
                    val calendarDay = calendar.get(Calendar.DAY_OF_WEEK)
                    
                    // Map Calendar day (Sun=1...Sat=7) to App day (Mon=1...Sun=7)
                    val currentAppDay = if (calendarDay == Calendar.SUNDAY) 7 else calendarDay - 1
                    
                    if (prefs.reminderDays.contains(currentAppDay)) {
                        NotificationHelper.showReminderNotification(context)
                    }
                    
                    // 2. Reschedule for the next occurrence
                    // This ensures the alarm loop continues even if we skipped today
                    ReminderScheduler.scheduleReminder(context, prefs.reminderTime, prefs.reminderDays)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                pendingResult.finish()
            }
        }
    }
}
