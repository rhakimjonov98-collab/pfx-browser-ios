import SwiftUI

@main
struct PFXBrowserApp: App {
    @StateObject private var store = CertificateStore.shared

    var body: some Scene {
        WindowGroup {
            ContentView()
                .environmentObject(store)
        }
    }
}
