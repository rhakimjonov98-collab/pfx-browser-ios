import Foundation
import Security

struct PFXCertificate: Identifiable, Hashable {
    let id = UUID()
    let identity: SecIdentity
    let certificate: SecCertificate
    let label: String
    let subject: String
    let issuer: String
    let notBefore: Date?
    let notAfter: Date?
    let pfxData: Data
    let password: String?

    var displayName: String { label.isEmpty ? subject : label }

    static func == (lhs: PFXCertificate, rhs: PFXCertificate) -> Bool { lhs.id == rhs.id }
    func hash(into hasher: inout Hasher) { hasher.combine(id) }
}
