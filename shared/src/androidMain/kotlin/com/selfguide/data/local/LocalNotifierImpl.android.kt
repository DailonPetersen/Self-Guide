package com.selfguide.data.local

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.selfguide.domain.repository.LocalNotifier
import com.selfguide.shared.R

internal const val POINT_CHANNEL_ID = "ponto_turistico_cerca"

actual class LocalNotifierImpl(private val context: Context) : LocalNotifier {

    private val channelId = POINT_CHANNEL_ID
    private val notificationIdPrefix = "ponto_"

    actual override fun showLocalNotification(pointId: String, title: String, message: String) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val notificationId = pointId.hashCode()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (notificationManager.getNotificationChannel(channelId) == null) {
                val channel = NotificationChannel(
                    channelId,
                    context.getString(R.string.point_notification_channel_name),
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = context.getString(R.string.point_notification_channel_description)
                    enableVibration(true)
                }
                notificationManager.createNotificationChannel(channel)
            }
        }

        val intent = Intent(Intent.ACTION_MAIN).apply {
            setClassName("com.selfguide.android", "com.selfguide.android.MainActivity")
            putExtra("ponto_id", pointId)
            putExtra("action", "open_details")
            // Same shape as the launcher intent, so the app icon later returns to this task.
            addCategory(Intent.CATEGORY_LAUNCHER)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_stat_point)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(notificationId, notification)
    }
}
