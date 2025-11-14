import SwiftUI
import Shared

@main
struct AaralinkApp: App {
    init() {
        KoinHelper.shared.start()
    }

    var body: some Scene {
        WindowGroup {
            LoginView()
        }
    }
}
