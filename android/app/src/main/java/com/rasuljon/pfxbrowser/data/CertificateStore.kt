package com.rasuljon.pfxbrowser.data

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKeys
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.security.KeyStore
import java.security.PrivateKey
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate
import java.security.MessageDigest
import java.util.Base64

class CertificateStore private constructor(private val context: Context) {

    private val prefsName = "pfx_certificates_v1"
    private val masterKeyAlias = MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC)
    private val prefs by lazy {
        EncryptedSharedPreferences.create(
            prefsName,
            masterKeyAlias,
            context,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    private val _certificates = mutableListOf<PfxCertificate>()
    val certificates: List<PfxCertificate> get() = _certificates.toList()

    var selected: PfxCertificate? = null
        private set

    init {
        loadPersisted()
    }

    fun importPfx(data: ByteArray, password: String): Result<List<PfxCertificate>> {
        return try {
            val imported = parsePfx(data, password)
            if (imported.isEmpty()) return Result.failure(IllegalStateException("No private key found in PFX"))
            _certificates.addAll(imported)
            if (selected == null) selected = _certificates.firstOrNull()
            persist()
            Result.success(imported)
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    fun select(cert: PfxCertificate?) {
        selected = cert
        persistSelection()
    }

    fun remove(cert: PfxCertificate) {
        _certificates.removeAll { it.id == cert.id }
        if (selected?.id == cert.id) selected = _certificates.firstOrNull()
        persist()
    }

    private fun parsePfx(data: ByteArray, password: String): List<PfxCertificate> {
        val ks = KeyStore.getInstance("PKCS12")
        ks.load(ByteArrayInputStream(data), password.toCharArray())
        val result = mutableListOf<PfxCertificate>()
        val aliases = ks.aliases().toList()
        for (alias in aliases) {
            if (!ks.isKeyEntry(alias)) continue
            val key = ks.getKey(alias, password.toCharArray()) as? PrivateKey ?: continue
            val chainArr = ks.getCertificateChain(alias) ?: continue
            val chain = chainArr.map { it as X509Certificate }.toTypedArray()
            if (chain.isEmpty()) continue
            val leaf = chain[0]
            val label = alias
            val subject = leaf.subjectX500Principal.name
            val issuer = leaf.issuerX500Principal.name
            val serial = leaf.serialNumber.toString(16)
            val fingerprint = sha256Fingerprint(leaf)
            val keySize = try { (key as? java.security.interfaces.RSAPrivateKey)?.modulus?.bitLength()
                ?: (key as? java.security.interfaces.ECPrivateKey)?.params?.curve?.field?.fieldSize } catch (_: Throwable) { null }
            val cert = PfxCertificate(
                label = label,
                subject = subject,
                issuer = issuer,
                serial = serial,
                notBefore = leaf.notBefore.time,
                notAfter = leaf.notAfter.time,
                fingerprintSha256 = fingerprint,
                keyAlgorithm = key.algorithm,
                keySize = keySize,
                pfxBase64 = Base64.getEncoder().encodeToString(data),
                password = password,
                privateKey = key,
                chain = chain
            )
            result.add(cert)
        }
        return result
    }

    private fun sha256Fingerprint(cert: X509Certificate): String {
        val md = MessageDigest.getInstance("SHA-256")
        val digest = md.digest(cert.encoded)
        return digest.joinToString(":") { "%02X".format(it) }
    }

    private fun persist() {
        val arr = JSONArray()
        for (c in _certificates) {
            val o = JSONObject()
            o.put("id", c.id)
            o.put("data", c.pfxBase64)
            o.put("password", c.password)
            arr.put(o)
        }
        prefs.edit().putString("items", arr.toString()).apply()
        persistSelection()
    }

    private fun persistSelection() {
        prefs.edit().putString("selected", selected?.id).apply()
    }

    private fun loadPersisted() {
        val raw = prefs.getString("items", null) ?: return
        val arr = JSONArray(raw)
        val selectedId = prefs.getString("selected", null)
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            val data = Base64.getDecoder().decode(o.getString("data"))
            val password = o.optString("password", "")
            val id = o.optString("id", "")
            try {
                val imported = parsePfx(data, password)
                for (c in imported) {
                    val cert = if (id.isNotBlank()) c.copy(id = id) else c
                    _certificates.add(cert)
                }
            } catch (_: Throwable) { }
        }
        // restore selected
        if (selectedId != null) {
            selected = _certificates.firstOrNull { it.id == selectedId } ?: _certificates.firstOrNull()
        } else {
            selected = _certificates.firstOrNull()
        }
    }

    companion object {
        @Volatile private var instance: CertificateStore? = null
        fun get(context: Context): CertificateStore =
            instance ?: synchronized(this) {
                instance ?: CertificateStore(context.applicationContext).also { instance = it }
            }
    }
}