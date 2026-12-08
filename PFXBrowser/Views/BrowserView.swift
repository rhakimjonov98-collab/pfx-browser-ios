import SwiftUI
import WebKit
import Security

struct BrowserView: View {
    @EnvironmentObject var store: CertificateStore
    @State private var urlText = "https://"
    @State private var currentURL: URL?

    private let gold = Color(hex: "D4AF37")
    private let charcoal = Color(hex: "121212")

    var body: some View {
        ZStack {
            charcoal.ignoresSafeArea()
            VStack(spacing: 0) {
                HStack(spacing: 10) {
                    HStack {
                        Image(systemName: "globe")
                            .foregroundColor(gold)
                        TextField("Enter URL", text: $urlText)
                            .foregroundColor(.white)
                            .autocapitalization(.none)
                            .disableAutocorrection(true)
                            .keyboardType(.URL)
                    }
                    .padding(.horizontal, 12)
                    .padding(.vertical, 10)
                    .background(
                        RoundedRectangle(cornerRadius: 12)
                            .fill(Color(hex: "1C1C1E"))
                            .overlay(RoundedRectangle(cornerRadius: 12).stroke(Color.white.opacity(0.08), lineWidth: 1))
                    )

                    Button {
                        let trimmed = urlText.trimmingCharacters(in: .whitespaces)
                        var candidate = trimmed
                        if !candidate.lowercased().hasPrefix("http") {
                            candidate = "https://" + candidate
                        }
                        if let u = URL(string: candidate) { currentURL = u }
                    } label: {
                        Image(systemName: "arrow.right.circle.fill")
                            .font(.title2)
                            .foregroundColor(gold)
                    }
                }
                .padding()

                if store.selected == nil {
                    HStack(spacing: 8) {
                        Image(systemName: "exclamationmark.triangle")
                            .foregroundColor(gold)
                        Text("Select a certificate in Vault first.")
                            .font(.caption)
                            .foregroundColor(.gray)
                    }
                    .padding(.bottom, 8)
                }

                WebView(url: currentURL, identity: store.selected?.identity)
                    .clipShape(RoundedRectangle(cornerRadius: 16))
                    .padding(.horizontal, 12)
                    .padding(.bottom, 12)
            }
        }
    }
}

struct WebView: UIViewRepresentable {
    let url: URL?
    let identity: SecIdentity?

    func makeCoordinator() -> Coordinator { Coordinator(identity: identity) }

    func makeUIView(context: Context) -> WKWebView {
        let config = WKWebViewConfiguration()
        let wv = WKWebView(frame: .zero, configuration: config)
        wv.navigationDelegate = context.coordinator
        wv.backgroundColor = .black
        wv.isOpaque = false
        return wv
    }

    func updateUIView(_ uiView: WKWebView, context: Context) {
        context.coordinator.identity = identity
        if let url = url, uiView.url != url {
            uiView.load(URLRequest(url: url))
        }
    }

    class Coordinator: NSObject, WKNavigationDelegate {
        var identity: SecIdentity?

        init(identity: SecIdentity?) { self.identity = identity }

        func webView(_ webView: WKWebView, didReceive challenge: URLAuthenticationChallenge, completionHandler: @escaping (URLSession.AuthChallengeDisposition, URLCredential?) -> Void) {
            if challenge.protectionSpace.authenticationMethod == NSURLAuthenticationMethodClientCertificate,
               let identity = identity {
                let credential = URLCredential(identity: identity, certificates: nil, persistence: .forSession)
                completionHandler(.useCredential, credential)
                return
            }
            completionHandler(.performDefaultHandling, nil)
        }

        func webView(_ webView: WKWebView, didFail navigation: WKNavigation!, withError error: Error) {
            print("Navigation failed: \(error.localizedDescription)")
        }
    }
}
