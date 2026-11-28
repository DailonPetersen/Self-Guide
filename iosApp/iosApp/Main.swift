import SwiftUI
import Shared

@main
struct SelfGuideApp: App {
    init() {
        InitKoin()
    }

    @UIApplicationDelegateAdaptor(AppDelegate.self) var appDelegate

    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}
