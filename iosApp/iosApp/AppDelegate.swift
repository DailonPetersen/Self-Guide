import UIKit
import UserNotifications
import Shared
import com.selfguide.presentation.navigation.AppNavigation

class AppDelegate: NSObject, UIApplicationDelegate, UNUserNotificationCenterDelegate {

    func application(
        _ application: UIApplication,
        didFinishLaunchingWithOptions launchOptions: [UIApplication.LaunchOptionsKey: Any]? = nil
    ) -> Bool {
        UNUserNotificationCenter.current().delegate = self
        requestNotificationPermission()
        return true
    }

    private func requestNotificationPermission() {
        let center = UNUserNotificationCenter.current()
        center.requestAuthorization(options: [.alert, .sound, .badge]) { granted, error in
            if let error = error {
                print("Erro ao solicitar permissão de notificação: \(error.localizedDescription)")
                return
            }
            if granted {
                DispatchQueue.main.async {
                    UIApplication.shared.registerForRemoteNotifications()
                }
            } else {
                print("Permissão de notificação negada pelo usuário")
            }
        }
    }

    func application(
        _ application: UIApplication,
        didRegisterForRemoteNotificationsWithDeviceToken deviceToken: Data
    ) {
        let tokenParts = deviceToken.map { data in String(format: "%02.2hhx", data) }
        let token = tokenParts.joined()
        print("Token APNs registrado: \(token)")

        let storage = PushTokenStorageImpl()
        storage.savePendingToken(token, "ios")
    }

    func application(
        _ application: UIApplication,
        didFailToRegisterForRemoteNotificationsWithError error: Error
    ) {
        print("Falha ao registrar para notificações remotas: \(error.localizedDescription)")
    }

    func application(
        _ application: UIApplication,
        didReceiveRemoteNotification userInfo: [AnyHashable: Any],
        fetchCompletionHandler completionHandler: @escaping (UIBackgroundFetchResult) -> Void
    ) {
        print("Notificação remota recebida em background: \(userInfo)")
        processRemoteNotification(userInfo)
        completionHandler(.newData)
    }

    func userNotificationCenter(
        _ center: UNUserNotificationCenter,
        didReceive response: UNNotificationResponse,
        withCompletionHandler completionHandler: @escaping () -> Void
    ) {
        let userInfo = response.notification.request.content.userInfo
        print("Usuário abriu notificação: \(userInfo)")
        if let pontoId = userInfo["ponto_id"] as? String {
            AppNavigation.navigateToDetail(pontoId)
        }
        completionHandler()
    }

    private func processRemoteNotification(_ userInfo: [AnyHashable: Any]) {
        guard let pontoId = userInfo["ponto_id"] as? String else { return }
        print("Processando notificação para ponto: \(pontoId)")
    }
}
