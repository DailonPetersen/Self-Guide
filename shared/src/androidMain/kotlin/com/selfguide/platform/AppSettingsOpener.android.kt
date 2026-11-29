package com.selfguide.platform

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.app.PendingIntent
import android.graphics.Color
import androidx.core.app.NotificationCompat
import com.selfguide.data.local.AndroidPreferences

actual fun openAppSettings() {
    val context = AndroidPreferences.getContext() ?: return
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
        data = Uri.fromParts("package", context.packageName, null)
        // Started from the application context, which has no task of its own.
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(intent)
}

actual fun showNotification(context: Any, pointId: String, title: String, message: String) {
    val ctx = context as Context
    val channelId = "ponto_turistico_cerca"
    val notificationId = pointId.hashCode()

    val notificationManager = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    if (notificationManager.getNotificationChannel(channelId) == null) {
        val channel = NotificationChannel(
            channelId,
            "Ponto Turístico Próximo",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            enableLights(true)
            lightColor = Color.BLUE
            enableVibration(true)
            description = "Notificações de pontos turísticos próximos"
        }
        notificationManager.createNotificationChannel(channel)
    }

    val intent = Intent().setClassName("com.selfguide.android", "com.selfguide.android.GeofenceBroadcastReceiver").apply {
        putExtra("ponto_id", pointId)
        putExtra("action", "open_details")
    }
    val pendingIntent = PendingIntent.getBroadcast(
        ctx,
        notificationId,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    val notification = NotificationCompat.Builder(ctx, channelId)
        .setSmallIcon(android.R.drawable.ic_dialog_info)
        .setContentTitle(title)
        .setContentText(message)
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setContentIntent(pendingIntent)
        .setAutoCancel(true)
        .build()

    notificationManager.notify(notificationId, notification)
}