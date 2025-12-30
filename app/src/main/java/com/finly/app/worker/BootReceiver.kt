package com.finly.app.worker

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.finly.app.data.dataStore
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val pendingResult = goAsync()
            val prefsRepository = com.finly.app.data.repository.UserPreferencesRepositoryImpl(context.dataStore)
            
            GlobalScope.launch {
                try {
                    val prefs = prefsRepository.getUserPreferences().first()
                    if (prefs.reminderEnabled) {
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
}
