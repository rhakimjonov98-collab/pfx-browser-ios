package com.rasuljon.pfxbrowser.data

import java.security.PrivateKey
import java.security.cert.X509Certificate
import java.util.UUID

data class PfxCertificate(
    val id: String = UUID.randomUUID().toString(),
    val label: String,
    val subject: String,
    val issuer: String,
    val serial: String,
    val notBefore: Long?,
    val notAfter: Long?,
    val fingerprintSha256: String,
    val keyAlgorithm: String,
    val keySize: Int?,
    val pfxBase64: String,
    val password: String,
    // runtime-only, not persisted
    val privateKey: PrivateKey? = null,
    val chain: Array<X509Certificate>? = null
) {
    val displayName: String get() = if (label.isBlank()) subject else label

    fun isExpired(now: Long = System.currentTimeMillis()): Boolean =
        notAfter != null && now > notAfter

    fun expiresSoon(days: Int = 30, now: Long = System.currentTimeMillis()): Boolean {
        if (notAfter == null) return false
        val threshold = now + days * 24L * 60 * 60 * 1000
        return notAfter in (now + 1)..threshold
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is PfxCertificate) return false
        return id == other.id
    }

    override fun hashCode(): Int = id.hashCode()
}