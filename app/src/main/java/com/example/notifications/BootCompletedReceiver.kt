package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.DivyaPanchangApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED
        ) {
            val app = context.applicationContext as? DivyaPanchangApp ?: return
            val pending = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val prefs = app.container.preferencesRepository.preferencesFlow.first()
                    app.container.reminderScheduler.rescheduleAllEnabled(
                        dailyEnabled = prefs.dailyPanchangNotifEnabled,
                        dailyHour = prefs.dailyNotifHour,
                        dailyMinute = prefs.dailyNotifMinute,
                        bbhagtiEnabled = prefs.bbhagtiVideoNotifEnabled
                    )
                } finally {
                    pending.finish()
                }
            }
        }
    }
}
