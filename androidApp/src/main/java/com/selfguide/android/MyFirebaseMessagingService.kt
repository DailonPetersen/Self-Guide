package com.selfguide.android

import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.selfguide.data.local.LocalNotifierImpl
import com.selfguide.data.local.PushTokenStorageImpl
import com.selfguide.domain.repository.LocalNotifier
import com.selfguide.domain.repository.PushTokenStorage

class MyFirebaseMessagingService : FirebaseMessagingService() {

    private val pushTokenStorage: PushTokenStorage = PushTokenStorageImpl()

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

        val notifier: LocalNotifier = LocalNotifierImpl(applicationContext)
        notifier.showLocalNotification(
            pointId = pontoId ?: "geral",
            title = titulo,
            message = notificationMessage
        )
    }

    companion object {
        private const val TAG = "MyFirebaseMessaging"
    }
}
