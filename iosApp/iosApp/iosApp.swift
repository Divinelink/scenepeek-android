import UIKit
import app

@main
class AppDelegate: UIResponder, UIApplicationDelegate {
    func application(
        _ application: UIApplication,
        didFinishLaunchingWithOptions launchOptions: [UIApplication.LaunchOptionsKey: Any]?
    ) -> Bool {
        InitializeKt.setup(isDebug: isDebug())
        return true
    }
}

private func isDebug() -> Bool {
    #if DEBUG
    return true
    #else
    return false
    #endif
}
