package com.example.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.DivyaPanchangApp

class BbhagtiNewVideoWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? DivyaPanchangApp ?: return Result.success()
        val forceNotify = inputData.getBoolean(KEY_FORCE_NOTIFY_LATEST, false)

        if (!NotificationHelper.hasNotificationPermission(applicationContext)) {
            return Result.success()
        }

        val outcome = app.container.bbhagtiNewVideoChecker.checkAndNotify(
            context = applicationContext,
            forceNotifyLatest = forceNotify
        )

        return if (outcome is NewVideoCheckResult.Failed && runAttemptCount < 2) {
            Result.retry()
        } else {
            Result.success()
        }
    }

    companion object {
        const val KEY_FORCE_NOTIFY_LATEST = "force_notify_latest"
    }
}
