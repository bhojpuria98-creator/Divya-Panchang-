package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.DivyaPanchangApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Triggered daily by AlarmManager.setAndAllowWhileIdle at 6:00 AM (or user-configured time).
 * Enqueues DailyPanchangWorker immediately for reliable off-main-thread delivery and
 * reschedules the next day's alarm automatically.
 */
class DailyPanchangAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext as? DivyaPanchangApp ?: return
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = app.container.preferencesRepository.preferencesFlow.first()
                if (prefs.dailyPanchangNotifEnabled) {
                    app.container.reminderScheduler.triggerDailyPanchangNow(isTest = false)
                    app.container.reminderScheduler.scheduleDailyPanchangAlarm(
                        hour24 = prefs.dailyNotifHour,
                        minute = prefs.dailyNotifMinute
                    )
                }
            } finally {
                pending.finish()
            }
        }
    }
}
