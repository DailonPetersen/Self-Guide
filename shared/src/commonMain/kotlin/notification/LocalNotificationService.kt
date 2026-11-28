package com.selfguide.notification

expect class LocalNotificationService {
    fun showLocalNotification(pointId: String, title: String, message: String)
}
