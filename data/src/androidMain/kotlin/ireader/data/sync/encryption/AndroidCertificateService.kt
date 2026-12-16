package ireader.data.sync.encryption

import android.content.Context
import ireader.domain.services.sync.CertificateService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.tls.HeldCertificate
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.security.KeyFactory
import java.security.KeyStore
import java.security.MessageDigest
import java.security.PrivateKey
import java.security.cert.Certificate
import java.security.cert.X509Certificate
import java.util.concurrent.TimeUnit

/**
 * Android implementation of CertificateService.
 *
 * Uses OkHttp TLS (`HeldCertificate`) for lightweight self-signed X.509 certificate
 * generation without pulling in BouncyCastle, and stores ephemeral keys in a BKS keystore.
 */
class AndroidCertificateService(
    private val context: Context
) : CertificateService {

    private val certificateDir = File(context.filesDir, "certificates")
    private val keystoreFile = File(certificateDir, "sync_keystore.bks")
    // Security: Use random password per session for ephemeral keystore
    private val keystorePassword: CharArray by lazy { generateRandomPassword() }

    companion object {
        private const val KEYSTORE_TYPE = "BKS"
        private const val KEY_ALGORITHM = "RSA"
    }

    init {
        if (!certificateDir.exists()) {
            certificateDir.mkdirs()
        }
    }

    override suspend fun generateSelfSignedCertificate(
        commonName: String,
        validityDays: Int
    ): Result<CertificateService.CertificateData> = withContext(Dispatchers.IO) {
        try {
            val heldCertificate = HeldCertificate.Builder()
                .commonName(commonName)
                .duration(validityDays.toLong().coerceAtLeast(1L), TimeUnit.DAYS)
                .rsa2048()
                .build()

            val certificate = heldCertificate.certificate
            val keyPair = heldCertificate.keyPair
            val fingerprint = calculateFingerprint(certificate.encoded)

            val certificateData = CertificateService.CertificateData(
                certificate = certificate.encoded,
                privateKey = keyPair.private.encoded,
                publicKey = keyPair.public.encoded,
                fingerprint = fingerprint
            )

            Result.success(certificateData)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun storeCertificate(
        alias: String,
        certificateData: CertificateService.CertificateData
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            // Load or create keystore
            val keyStore = KeyStore.getInstance(KEYSTORE_TYPE)
            if (keystoreFile.exists()) {
                FileInputStream(keystoreFile).use { fis ->
                    keyStore.load(fis, keystorePassword)
                }
            } else {
                keyStore.load(null, keystorePassword)
            }
            
            // Reconstruct certificate and private key
            val certFactory = java.security.cert.CertificateFactory.getInstance("X.509")
            val certificate = certFactory.generateCertificate(
                certificateData.certificate.inputStream()
            ) as X509Certificate
            
            val keyFactory = KeyFactory.getInstance(KEY_ALGORITHM)
            val privateKeySpec = java.security.spec.PKCS8EncodedKeySpec(certificateData.privateKey)
            val privateKey = keyFactory.generatePrivate(privateKeySpec)
            
            // Store in keystore
            keyStore.setKeyEntry(
                alias,
                privateKey,
                keystorePassword,
                arrayOf<Certificate>(certificate)
            )
            
            // Save keystore to file
            FileOutputStream(keystoreFile).use { fos ->
                keyStore.store(fos, keystorePassword)
            }
            
            Result.success(Unit)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun retrieveCertificate(alias: String): Result<CertificateService.CertificateData> = withContext(Dispatchers.IO) {
        try {
            if (!keystoreFile.exists()) {
                return@withContext Result.failure(Exception("Keystore not found"))
            }
            
            val keyStore = KeyStore.getInstance(KEYSTORE_TYPE)
            FileInputStream(keystoreFile).use { fis ->
                keyStore.load(fis, keystorePassword)
            }
            
            if (!keyStore.containsAlias(alias)) {
                return@withContext Result.failure(Exception("Certificate not found: $alias"))
            }
            
            val certificate = keyStore.getCertificate(alias) as X509Certificate
            val privateKey = keyStore.getKey(alias, keystorePassword) as PrivateKey
            val publicKey = certificate.publicKey
            
            val fingerprint = calculateFingerprint(certificate.encoded)
            
            val certificateData = CertificateService.CertificateData(
                certificate = certificate.encoded,
                privateKey = privateKey.encoded,
                publicKey = publicKey.encoded,
                fingerprint = fingerprint
            )
            
            Result.success(certificateData)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override fun verifyCertificateFingerprint(
        certificate: ByteArray,
        expectedFingerprint: String
    ): Boolean {
        return try {
            val actualFingerprint = calculateFingerprint(certificate)
            actualFingerprint.equals(expectedFingerprint, ignoreCase = true)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            false
        }
    }
    
    override fun calculateFingerprint(certificate: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(certificate)
        return hash.joinToString(":") { "%02X".format(it) }
    }
    
    override suspend fun deleteCertificate(alias: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            if (!keystoreFile.exists()) {
                return@withContext Result.success(Unit)
            }
            
            val keyStore = KeyStore.getInstance(KEYSTORE_TYPE)
            FileInputStream(keystoreFile).use { fis ->
                keyStore.load(fis, keystorePassword)
            }
            
            if (keyStore.containsAlias(alias)) {
                keyStore.deleteEntry(alias)
                
                FileOutputStream(keystoreFile).use { fos ->
                    keyStore.store(fos, keystorePassword)
                }
            }
            
            Result.success(Unit)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun certificateExists(alias: String): Boolean = withContext(Dispatchers.IO) {
        try {
            if (!keystoreFile.exists()) {
                return@withContext false
            }
            
            val keyStore = KeyStore.getInstance(KEYSTORE_TYPE)
            FileInputStream(keystoreFile).use { fis ->
                keyStore.load(fis, keystorePassword)
            }
            
            keyStore.containsAlias(alias)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            false
        }
    }
    
    /**
     * Generate a random password for keystore.
     * 
     * Security: Each session uses a different random password for the keystore.
     * This is acceptable for certificate storage as certificates are not secret.
     */
    private fun generateRandomPassword(): CharArray {
        val random = java.security.SecureRandom()
        val passwordBytes = ByteArray(32)
        random.nextBytes(passwordBytes)
        return android.util.Base64.encodeToString(passwordBytes, android.util.Base64.NO_WRAP).toCharArray()
    }
}
