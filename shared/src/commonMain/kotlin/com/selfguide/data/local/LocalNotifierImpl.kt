package com.selfguide.data.local

import com.selfguide.domain.repository.LocalNotifier

expect class LocalNotifierImpl : LocalNotifier {
    override fun showLocalNotification(pointId: String, title: String, message: String)
}
