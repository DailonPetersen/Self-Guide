package com.selfguide.android

import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.selfguide.notification.LocalNotificationService
import com.selfguide.notification.PushTokenStorage

class MyFirebaseMessagingService : FirebaseMessagingService() {

    private val pushTokenStorage = PushTokenStorage()

    override fun onNewToken(token: String) {
        Log.d(TAG, "Novo token FCM: $token")
        pushTokenStorage.savePendingToken(token, "android")
        Log.d(TAG, "Token FCM salvo localmente, será sincronizado com Supabase após login")
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        Log.d(TAG, "Mensagem recebida de: ${remoteMessage.from}")

        val data = remoteMessage.data
        val titulo = remoteMessage.notification?.title
            ?: data["titulo"]
            ?: "Atualização"
        val mensagem = remoteMessage.notification?.body
            ?: data["mensagem"]
            ?: ""
        val pontoId = data["ponto_id"]

        val notificationMessage = if (pontoId != null) {
            "$mensagem (Ponto: $pontoId)"
        } else {
            mensagem
        }

        LocalNotificationService(applicationContext).showLocalNotification(
            pointId = pontoId ?: "geral",
            title = titulo,
            message = notificationMessage
        )
    }

    companion object {
        private const val TAG = "MyFirebaseMessaging"
    }
}
