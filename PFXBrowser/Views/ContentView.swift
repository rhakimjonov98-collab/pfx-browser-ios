import SwiftUI

struct ContentView: View {
    var body: some View {
        TabView {
            CertificateListView()
                .tabItem { Label("Vault", systemImage: "key.fill") }
            BrowserView()
                .tabItem { Label("Browser", systemImage: "globe") }
        }
        .preferredColorScheme(.dark)
        .accentColor(Color(hex: "D4AF37"))
    }
}

extension Color {
    init(hex: String) {
        let hex = hex.trimmingCharacters(in: CharacterSet.alphanumerics.inverted)
        var int: UInt64 = 0
        Scanner(string: hex).scanHexInt64(&int)
        let r, g, b: UInt64
        switch hex.count {
        case 6:
            (r, g, b) = ((int >> 16) & 0xFF, (int >> 8) & 0xFF, int & 0xFF)
        default:
            (r, g, b) = (0, 0, 0)
        }
        self.init(.sRGB, red: Double(r) / 255, green: Double(g) / 255, blue: Double(b) / 255)
    }
}
