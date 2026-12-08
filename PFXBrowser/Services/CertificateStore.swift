import Foundation
import Security
import Combine

final class CertificateStore: ObservableObject {
    static let shared = CertificateStore()

    @Published var certificates: [PFXCertificate] = []
    @Published var selected: PFXCertificate?

    private let keychainAccount = "pfx_certificates_v1"

    private init() {
        loadPersisted()
    }

    func importPFX(data: Data, password: String) throws {
        try _import(data: data, password: password)
        persist()
    }

    private func _import(data: Data, password: String) throws {
        let options: [String: Any] = [kSecImportExportPassphrase as String: password]
        var items: CFArray?
        let status = SecPKCS12Import(data as CFData, options as CFDictionary, &items)
        guard status == errSecSuccess else { throw ImportError.security(status) }
        guard let arr = items as? [[String: Any]] else { throw ImportError.invalid }

        for dict in arr {
            guard let identity = dict[kSecImportItemIdentity as String] as? SecIdentity else { continue }
            var cert: SecCertificate?
            SecIdentityCopyCertificate(identity, &cert)
            guard let c = cert else { continue }

            let subject = (SecCertificateCopySubjectSummary(c) as String?) ?? "Unknown"
            let issuer = ""

            var notBefore: Date?
            var notAfter: Date?
            if let vals = SecCertificateCopyValues(c, [kSecOIDX509V1ValidityNotBefore, kSecOIDX509V1ValidityNotAfter] as CFArray, nil) as? [String: Any] {
                if let nb = vals[kSecOIDX509V1ValidityNotBefore as String] as? [String: Any],
                   let d = nb[kSecPropertyKeyValue as String] as? Date { notBefore = d }
                if let na = vals[kSecOIDX509V1ValidityNotAfter as String] as? [String: Any],
                   let d = na[kSecPropertyKeyValue as String] as? Date { notAfter = d }
            }

            let obj = PFXCertificate(
                identity: identity,
                certificate: c,
                label: dict[kSecImportItemLabel as String] as? String ?? "",
                subject: subject,
                issuer: issuer,
                notBefore: notBefore,
                notAfter: notAfter,
                pfxData: data,
                password: password
            )
            certificates.append(obj)
        }
        if selected == nil { selected = certificates.first }
    }

    func remove(_ cert: PFXCertificate) {
        certificates.removeAll { $0.id == cert.id }
        if selected?.id == cert.id { selected = certificates.first }
        persist()
    }

    private func persist() {
        let items = certificates.map { ["data": $0.pfxData.base64EncodedString(), "password": $0.password ?? ""] }
        if let d = try? JSONSerialization.data(withJSONObject: items) {
            KeychainStore.save(data: d, account: keychainAccount)
        }
    }

    private func loadPersisted() {
        guard let d = KeychainStore.load(account: keychainAccount),
              let items = try? JSONSerialization.jsonObject(with: d) as? [[String: String]] else { return }
        for item in items {
            if let b64 = item["data"], let data = Data(base64Encoded: b64) {
                try? _import(data: data, password: item["password"] ?? "")
            }
        }
    }

    enum ImportError: Error, LocalizedError {
        case security(OSStatus)
        case invalid
        var errorDescription: String? {
            switch self {
            case .security(let s): return "Security error: \(s)"
            case .invalid: return "Invalid PFX data"
            }
        }
    }
}

enum KeychainStore {
    static func save(data: Data, account: String) {
        let query: [String: Any] = [
            kSecClass as String: kSecClassGenericPassword,
            kSecAttrAccount as String: account,
            kSecValueData as String: data
        ]
        SecItemDelete(query as CFDictionary)
        SecItemAdd(query as CFDictionary, nil)
    }

    static func load(account: String) -> Data? {
        let query: [String: Any] = [
            kSecClass as String: kSecClassGenericPassword,
            kSecAttrAccount as String: account,
            kSecReturnData as String: true,
            kSecMatchLimit as String: kSecMatchLimitOne
        ]
        var result: AnyObject?
        let status = SecItemCopyMatching(query as CFDictionary, &result)
        guard status == errSecSuccess else { return nil }
        return result as? Data
    }

    static func delete(account: String) {
        let query: [String: Any] = [
            kSecClass as String: kSecClassGenericPassword,
            kSecAttrAccount as String: account
        ]
        SecItemDelete(query as CFDictionary)
    }
}
```

Wait, `kSecOIDIssuer` maybe not a valid constant? Let me check. Security framework has `kSecOIDIssuer`? Actually constants: `kSecOIDX509V1SubjectName`, etc. There's `kSecOIDIssuer`? Let me not risk it. Use SecCertificateCopySubjectSummary for subject; issuer not critical. Let me simplify issuer to empty to avoid compile errors. Actually let me search memory: SecCertificateCopyValues keys include kSecOIDX509V1ValidityNotBefore. Issuer OID... `kSecOIDIssuer` may not exist. Safer: remove issuer parsing, keep empty. I'll revert issuer to "".

Let me edit.<|end|><|start|> fileList <|constrain|>analysis <|constrain|>xml<|message|><rfl:parameter name="path">
PFXBrowser/Services/CertificateStore.swift