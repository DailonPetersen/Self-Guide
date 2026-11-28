package com.selfguide.data.local

import com.selfguide.domain.repository.LocalNotifier
import platform.Foundation.NSUUID
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNUserNotificationCenter

actual class LocalNotifierImpl : LocalNotifier {

    actual override fun showLocalNotification(pointId: String, title: String, message: String) {
        val center = UNUserNotificationCenter.currentNotificationCenter
        val content = UNMutableNotificationContent().apply {
            this.title = title
            this.body = message
            this.sound = platform.UserNotifications.UNNotificationSound.defaultSound
            this.userInfo = mapOf("ponto_id" to pointId)
        }

        val request = UNNotificationRequest.requestWithIdentifier(
            identifier = NSUUID.UUID().UUIDString,
            content = content,
            trigger = null
        )

        center.addNotificationRequest(request) { error ->
            if (error != null) {
                println("Erro ao agendar notificação local: ${error.localizedDescription}")
            }
        }
    }
}
