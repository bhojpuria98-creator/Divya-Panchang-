package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

object NotificationHelper {

    const val CHANNEL_DAILY_PANCHANG = "divya_daily_panchang"
    const val CHANNEL_VRAT_FESTIVAL = "divya_vrat_festival"
    const val CHANNEL_BBHAGTI_UPDATES = "divya_bbhagti_videos"

    const val EXTRA_OPEN_ROUTE = "extra_open_route"
    const val EXTRA_VIDEO_ID = "extra_bbhagti_video_id"
    const val ROUTE_VALUE_PANCHANG = "panchang"
    const val ROUTE_VALUE_CALENDAR = "calendar"
    const val ROUTE_VALUE_BBHAGTI = "bbhagti"

    const val NOTIF_ID_DAILY_PANCHANG = 1001
    const val NOTIF_ID_BBHAGTI_NEW_VIDEO = 4001

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            val dailyChannel = NotificationChannel(
                CHANNEL_DAILY_PANCHANG,
                context.getString(R.string.notification_channel_daily_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.notification_channel_daily_desc)
            }

            val vratChannel = NotificationChannel(
                CHANNEL_VRAT_FESTIVAL,
                context.getString(R.string.notification_channel_vrat_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.notification_channel_vrat_desc)
            }

            val bbhagtiChannel = NotificationChannel(
                CHANNEL_BBHAGTI_UPDATES,
                context.getString(R.string.notification_channel_bbhagti_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.notification_channel_bbhagti_desc)
            }

            manager.createNotificationChannel(dailyChannel)
            manager.createNotificationChannel(vratChannel)
            manager.createNotificationChannel(bbhagtiChannel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun buildNotification(
        context: Context,
        channelId: String,
        notificationId: Int,
        title: String,
        body: String,
        openRoute: String? = null,
        videoId: String? = null,
        watchActionLabel: String? = null
    ): android.app.Notification {
        ensureChannels(context)

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            if (!openRoute.isNullOrBlank()) {
                putExtra(EXTRA_OPEN_ROUTE, openRoute)
            }
            if (!videoId.isNullOrBlank()) {
                putExtra(EXTRA_VIDEO_ID, videoId)
            }
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        if (!videoId.isNullOrBlank() && !watchActionLabel.isNullOrBlank()) {
            val watchIntent = Intent(
                Intent.ACTION_VIEW,
                android.net.Uri.parse("https://www.youtube.com/watch?v=$videoId")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val watchPendingIntent = PendingIntent.getActivity(
                context,
                notificationId + 50,
                watchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            builder.addAction(
                android.R.drawable.ic_media_play,
                watchActionLabel,
                watchPendingIntent
            )
        }

        return builder.build()
    }

    fun postNotification(
        context: Context,
        channelId: String,
        notificationId: Int,
        title: String,
        body: String,
        openRoute: String? = null,
        videoId: String? = null,
        watchActionLabel: String? = null
    ) {
        if (!hasNotificationPermission(context)) return
        val notification = buildNotification(
            context = context,
            channelId = channelId,
            notificationId = notificationId,
            title = title,
            body = body,
            openRoute = openRoute,
            videoId = videoId,
            watchActionLabel = watchActionLabel
        )
        runCatching {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        }
    }
}
