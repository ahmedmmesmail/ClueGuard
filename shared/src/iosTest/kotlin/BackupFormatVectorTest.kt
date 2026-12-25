import com.codenytra.amme.clueguard.backup.createBackupCrypto
import com.codenytra.amme.clueguard.security.SecurityResult
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlinx.coroutines.runBlocking

/** The file was built outside the app, so both platforms must read the same format. */
@OptIn(ExperimentalEncodingApi::class)
class BackupFormatVectorTest {
    @Test
    fun opensKnownBackup() {
        runBlocking {
            val file = Base64.decode(
                "Q0cBAAECAwQFBgcICQoLDA0ODwAJJ8AQERITFBUWFxgZGhscHR4fTPDtn4ZjRK2xDQKmvU5rfh0JrdPnpvmx7Q8I+VlQn1ENnPrhETBIQ8pExTn8zQFIVr9GUsk9cptsdOagDCwjww=="
            )
            val result = createBackupCrypto().decrypt("Vault-pass-عربي".toCharArray(), file)
            assertIs<SecurityResult.Success<ByteArray>>(result)
            assertEquals("cross-platform backup ✓", result.data.decodeToString())
        }
    }
}
