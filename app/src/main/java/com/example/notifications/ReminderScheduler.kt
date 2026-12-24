package com.example.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.work.*
import com.example.data.repository.ReminderRepository
import com.example.domain.model.ReminderItem
import java.util.Calendar
import java.util.concurrent.TimeUnit

class ReminderScheduler(
    private val context: Context,
    private val reminderRepository: ReminderRepository
) {
    companion object {
        const val DAILY_WORK_NAME = "divya_daily_panchang_work"
        const val BBHAGTI_VIDEO_WORK_NAME = "divya_bbhagti_new_video_work"
        private const val DAILY_ALARM_REQUEST_CODE = 6000

        fun computeNextTriggerMillis(
            hour24: Int,
            minute: Int,
            nowMillis: Long = System.currentTimeMillis()
        ): Long {
            val now = Calendar.getInstance().apply { timeInMillis = nowMillis }
            val target = Calendar.getInstance().apply {
                timeInMillis = nowMillis
                set(Calendar.HOUR_OF_DAY, hour24.coerceIn(0, 23))
                set(Calendar.MINUTE, minute.coerceIn(0, 59))
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                if (!after(now)) {
                    add(Calendar.DAY_OF_MONTH, 1)
                }
            }
            return target.timeInMillis
        }
    }

    private fun workManager(): WorkManager? {
        return runCatching {
            if (!WorkManager.isInitialized()) {
                WorkManager.initialize(
                    context.applicationContext,
                    Configuration.Builder().build()
                )
            }
            WorkManager.getInstance(context)
        }.getOrNull()
    }

    fun scheduleDailyPanchangAlarm(hour24: Int = 6, minute: Int = 0) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, DailyPanchangAlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            DAILY_ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val triggerAt = computeNextTriggerMillis(hour24, minute)
        // Uses Play-policy compliant setAndAllowWhileIdle without restricted exact-alarm permissions
        runCatching {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAt,
                pendingIntent
            )
        }
    }

    fun cancelDailyPanchangAlerts() {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, DailyPanchangAlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            DAILY_ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
        }
        workManager()?.cancelUniqueWork(DAILY_WORK_NAME)
    }

    fun scheduleDailyPanchangWorker(
        hour24: Int = 6,
        minute: Int = 0,
        policy: ExistingPeriodicWorkPolicy = ExistingPeriodicWorkPolicy.UPDATE
    ) {
        val triggerAt = computeNextTriggerMillis(hour24, minute)
        val initialDelayMinutes = ((triggerAt - System.currentTimeMillis()) / 60_000L).coerceAtLeast(1L)

        val request = PeriodicWorkRequestBuilder<DailyPanchangWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(initialDelayMinutes, TimeUnit.MINUTES)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15, TimeUnit.MINUTES)
            .build()

        workManager()?.enqueueUniquePeriodicWork(
            DAILY_WORK_NAME,
            policy,
            request
        )
        scheduleDailyPanchangAlarm(hour24, minute)
    }

    fun scheduleBbhagtiNewVideoWorker(
        policy: ExistingPeriodicWorkPolicy = ExistingPeriodicWorkPolicy.KEEP
    ) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val request = PeriodicWorkRequestBuilder<BbhagtiNewVideoWorker>(1, TimeUnit.HOURS)
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15, TimeUnit.MINUTES)
            .build()

        workManager()?.enqueueUniquePeriodicWork(
            BBHAGTI_VIDEO_WORK_NAME,
            policy,
            request
        )
    }

    fun cancelBbhagtiNewVideoWorker() {
        workManager()?.cancelUniqueWork(BBHAGTI_VIDEO_WORK_NAME)
    }

    fun triggerDailyPanchangNow(isTest: Boolean = false) {
        val request = OneTimeWorkRequestBuilder<DailyPanchangWorker>()
            .setInputData(workDataOf(DailyPanchangWorker.KEY_IS_TEST to isTest))
            .build()
        workManager()?.enqueue(request)
    }

    fun triggerTestPanchangNotificationNow() {
        triggerDailyPanchangNow(isTest = true)
    }

    fun triggerTestBbhagtiVideoNotificationNow() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val request = OneTimeWorkRequestBuilder<BbhagtiNewVideoWorker>()
            .setConstraints(constraints)
            .setInputData(workDataOf(BbhagtiNewVideoWorker.KEY_FORCE_NOTIFY_LATEST to true))
            .build()
        workManager()?.enqueue(request)
    }

    fun scheduleReminderAlarm(item: ReminderItem) {
        if (!item.isEnabled || item.triggerAtMillis <= System.currentTimeMillis()) return
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderAlarmReceiver::class.java).apply {
            putExtra(ReminderAlarmReceiver.EXTRA_ID, item.id)
            putExtra(ReminderAlarmReceiver.EXTRA_TITLE, item.title)
            putExtra(ReminderAlarmReceiver.EXTRA_MESSAGE, item.message)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            item.id.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        // Uses Play-policy compliant setAndAllowWhileIdle without requiring restricted USE_EXACT_ALARM
        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            item.triggerAtMillis,
            pendingIntent
        )
    }

    fun cancelReminderAlarm(reminderId: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderAlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            reminderId.toInt(),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
        }
    }

    suspend fun rescheduleAllEnabled(
        dailyEnabled: Boolean = true,
        dailyHour: Int = 6,
        dailyMinute: Int = 0,
        bbhagtiEnabled: Boolean = true
    ) {
        if (dailyEnabled) {
            scheduleDailyPanchangWorker(dailyHour, dailyMinute, ExistingPeriodicWorkPolicy.UPDATE)
        } else {
            cancelDailyPanchangAlerts()
        }
        if (bbhagtiEnabled) {
            scheduleBbhagtiNewVideoWorker(ExistingPeriodicWorkPolicy.KEEP)
        } else {
            cancelBbhagtiNewVideoWorker()
        }
        reminderRepository.getEnabledOnce().forEach { scheduleReminderAlarm(it) }
    }
}
