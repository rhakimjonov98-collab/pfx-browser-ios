import SwiftUI
import UniformTypeIdentifiers

struct CertificateListView: View {
    @EnvironmentObject var store: CertificateStore
    @State private var showImporter = false
    @State private var password = ""
    @State private var pendingData: Data?
    @State private var showPasswordPrompt = false
    @State private var importError: String?

    private let gold = Color(hex: "D4AF37")
    private let charcoal = Color(hex: "121212")
    private let card = Color(hex: "1C1C1E")

    var body: some View {
        NavigationView {
            ZStack {
                charcoal.ignoresSafeArea()
                if store.certificates.isEmpty {
                    VStack(spacing: 12) {
                        Image(systemName: "key.viewfinder")
                            .font(.system(size: 48, weight: .light))
                            .foregroundColor(gold)
                        Text("No certificates")
                            .font(.system(.title3, design: .serif))
                            .foregroundColor(.white)
                        Text("Import a .pfx to begin")
                            .font(.caption)
                            .foregroundColor(.gray)
                    }
                } else {
                    List {
                        ForEach(store.certificates) { cert in
                            CertificateRow(cert: cert, isSelected: store.selected?.id == cert.id)
                                .listRowBackground(Color.clear)
                                .listRowSeparator(.hidden)
                                .contentShape(Rectangle())
                                .onTapGesture { store.selected = cert }
                                .swipeActions {
                                    Button(role: .destructive) { store.remove(cert) } label: {
                                        Label("Delete", systemImage: "trash")
                                    }
                                }
                        }
                    }
                    .listStyle(.plain)
                    .scrollContentBackground(.hidden)
                }
            }
            .navigationTitle("Vault")
            .navigationBarTitleDisplayMode(.large)
            .toolbar {
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button { showImporter = true } label: {
                        Image(systemName: "plus.circle.fill")
                            .foregroundColor(gold)
                            .font(.title3)
                    }
                }
            }
        }
        .fileImporter(isPresented: $showImporter, allowedContentTypes: [.data]) { result in
            switch result {
            case .success(let url):
                guard url.startAccessingSecurityScopedResource() else { return }
                defer { url.stopAccessingSecurityScopedResource() }
                do {
                    let data = try Data(contentsOf: url)
                    pendingData = data
                    showPasswordPrompt = true
                } catch {
                    importError = error.localizedDescription
                }
            case .failure(let error):
                importError = error.localizedDescription
            }
        }
        .alert("PFX password", isPresented: $showPasswordPrompt) {
            SecureField("Password", text: $password)
            Button("Import") {
                if let data = pendingData {
                    do { try store.importPFX(data: data, password: password) }
                    catch { importError = error.localizedDescription }
                }
                password = ""
                pendingData = nil
            }
            Button("Cancel", role: .cancel) {
                password = ""
                pendingData = nil
            }
        } message: {
            Text("Enter the password for this .pfx file.")
        }
        .alert("Error", isPresented: Binding(
            get: { importError != nil },
            set: { if !$0 { importError = nil } }
        )) {
            Button("OK") { importError = nil }
        } message: {
            Text(importError ?? "")
        }
    }
}

struct CertificateRow: View {
    let cert: PFXCertificate
    let isSelected: Bool
    private let gold = Color(hex: "D4AF37")

    var body: some View {
        HStack(spacing: 14) {
            ZStack {
                Circle()
                    .fill(LinearGradient(colors: [gold.opacity(0.3), .clear], startPoint: .topLeading, endPoint: .bottomTrailing))
                    .frame(width: 44, height: 44)
                Image(systemName: "key.fill")
                    .foregroundColor(gold)
            }
            VStack(alignment: .leading, spacing: 4) {
                Text(cert.displayName)
                    .font(.system(.headline, design: .serif))
                    .foregroundColor(.white)
                Text(cert.subject)
                    .font(.caption)
                    .foregroundColor(.gray)
                    .lineLimit(1)
                if let na = cert.notAfter {
                    Text("Expires \(na, style: .date)")
                        .font(.caption2)
                        .foregroundColor(na < Date() ? .red : .gray)
                }
            }
            Spacer()
            if isSelected {
                Image(systemName: "checkmark.seal.fill")
                    .foregroundColor(gold)
            }
        }
        .padding(14)
        .background(
            RoundedRectangle(cornerRadius: 14)
                .fill(Color(hex: "1C1C1E"))
                .overlay(
                    RoundedRectangle(cornerRadius: 14)
                        .stroke(isSelected ? gold : Color.white.opacity(0.06), lineWidth: isSelected ? 1.5 : 1)
                )
        )
        .padding(.vertical, 4)
    }
}
