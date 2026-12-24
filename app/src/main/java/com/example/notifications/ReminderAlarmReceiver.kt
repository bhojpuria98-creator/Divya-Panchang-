package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class ReminderAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra(EXTRA_TITLE) ?: "दिव्य पंचांग स्मरण"
        val message = intent.getStringExtra(EXTRA_MESSAGE) ?: "आज का शुभ व्रत एवं पंचांग देखें।"
        val id = intent.getLongExtra(EXTRA_ID, System.currentTimeMillis()).toInt()

        NotificationHelper.postNotification(
            context = context,
            channelId = NotificationHelper.CHANNEL_VRAT_FESTIVAL,
            notificationId = 3000 + (id % 1000),
            title = title,
            body = message
        )
    }

    companion object {
        const val EXTRA_ID = "extra_reminder_id"
        const val EXTRA_TITLE = "extra_reminder_title"
        const val EXTRA_MESSAGE = "extra_reminder_message"
    }
}
