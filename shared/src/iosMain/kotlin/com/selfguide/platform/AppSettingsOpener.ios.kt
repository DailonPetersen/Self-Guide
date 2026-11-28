package com.selfguide.platform

import platform.UIKit.UIApplication
import platform.Foundation.NSURL
import platform.UserNotifications.UNUserNotificationCenter
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.Foundation.NSUUID

actual fun openAppSettings() {
    val settingsUrl = NSURL.URLWithString("UIApplication.openSettingsURLString")
    if (settingsUrl != null) {
        UIApplication.sharedApplication.openURL(settingsUrl)
    }
}

actual fun showNotification(context: Any, pointId: String, title: String, message: String) {
    val center = UNUserNotificationCenter.currentNotificationCenter
    val content = UNMutableNotificationContent()
    content.title = title
    content.body = message
    content.sound = null

    val request = UNNotificationRequest.requestWithIdentifier(
        identifier = NSUUID.UUID().UUIDString,
        content = content,
        trigger = null
    )
    center.addNotificationRequest(request)
}