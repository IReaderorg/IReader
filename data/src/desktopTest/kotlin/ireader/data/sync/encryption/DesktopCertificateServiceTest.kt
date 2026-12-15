package ireader.data.sync.encryption

import kotlinx.coroutines.test.runTest
import java.io.ByteArrayInputStream
import java.nio.file.Files
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DesktopCertificateServiceTest {

    private lateinit var tempDir: java.io.File
    private lateinit var service: DesktopCertificateService

    @BeforeTest
    fun setUp() {
        tempDir = Files.createTempDirectory("ireader-cert-test").toFile()
        service = DesktopCertificateService(certificateDir = tempDir)
    }

    @AfterTest
    fun tearDown() {
        tempDir.deleteRecursively()
    }

    @Test
    fun `generates valid self-signed X509 certificate with HeldCertificate`() = runTest {
        val result = service.generateSelfSignedCertificate(commonName = "ireader-test.local", validityDays = 30)

        assertTrue(result.isSuccess, "Expected certificate generation to succeed: ${result.exceptionOrNull()}")
        val data = result.getOrThrow()
        assertTrue(data.certificate.isNotEmpty())
        assertTrue(data.privateKey.isNotEmpty())
        assertTrue(data.publicKey.isNotEmpty())
        assertTrue(data.fingerprint.matches(Regex("^([0-9A-F]{2}:){31}[0-9A-F]{2}$")))

        val certFactory = CertificateFactory.getInstance("X.509")
        val cert = certFactory.generateCertificate(ByteArrayInputStream(data.certificate)) as X509Certificate
        assertTrue(cert.subjectX500Principal.name.contains("CN=ireader-test.local"))
        assertTrue(service.verifyCertificateFingerprint(data.certificate, data.fingerprint))
        assertFalse(service.verifyCertificateFingerprint(data.certificate, "00:11:22"))
    }

    @Test
    fun `stores retrieves and deletes certificate in keystore`() = runTest {
        val generated = service.generateSelfSignedCertificate("ireader-sync", 7).getOrThrow()

        assertFalse(service.certificateExists("device-1"))
        assertTrue(service.storeCertificate("device-1", generated).isSuccess)
        assertTrue(service.certificateExists("device-1"))

        val loaded = service.retrieveCertificate("device-1").getOrThrow()
        assertContentEquals(generated.certificate, loaded.certificate)
        assertContentEquals(generated.privateKey, loaded.privateKey)
        assertEquals(generated.fingerprint, loaded.fingerprint)

        assertTrue(service.deleteCertificate("device-1").isSuccess)
        assertFalse(service.certificateExists("device-1"))
    }
}
