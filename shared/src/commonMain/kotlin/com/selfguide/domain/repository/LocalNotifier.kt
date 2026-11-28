package com.selfguide.domain.repository

interface LocalNotifier {

    fun showLocalNotification(pointId: String, title: String, message: String)
}
