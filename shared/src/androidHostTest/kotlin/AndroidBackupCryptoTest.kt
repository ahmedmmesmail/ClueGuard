import com.codenytra.amme.clueguard.security.AndroidBackupCrypto
import com.codenytra.amme.clueguard.security.SecurityError
import com.codenytra.amme.clueguard.security.SecurityResult
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AndroidBackupCryptoTest {

    private val crypto = AndroidBackupCrypto()
    val data = "hello".encodeToByteArray()

    @Test
    fun roundTrip() = runBlocking {
        val encrypted = crypto.encrypt("pass123".toCharArray(), data)
        assertTrue(encrypted is SecurityResult.Success)

        val decrypted = crypto.decrypt("pass123".toCharArray(), encrypted.data)
        assertTrue(decrypted is SecurityResult.Success)

        assertContentEquals(data, decrypted.data)
    }

    @Test
    fun wrongPassword() = runBlocking {
        val encrypted = crypto.encrypt("pass123".toCharArray(), data)
        assertTrue(encrypted is SecurityResult.Success)

        val decrypted = crypto.decrypt("wrong".toCharArray(), encrypted.data)
        assertTrue(decrypted is SecurityResult.Error)

        assertEquals(SecurityError.WRONG_PASSWORD_OR_CORRUPTED, decrypted.cause)
    }

    @Test
    fun tamperedFile() = runBlocking {
        val dat = "hello".encodeToByteArray()

        val encrypted = crypto.encrypt("pass123".toCharArray(), dat)
        assertTrue(encrypted is SecurityResult.Success)

        val bytes = encrypted.data
        bytes[39] = (bytes[39].toInt() xor 1).toByte()

        val decrypted = crypto.decrypt("pass123".toCharArray(), bytes)
        assertTrue(decrypted is SecurityResult.Error)

        assertEquals(SecurityError.WRONG_PASSWORD_OR_CORRUPTED, decrypted.cause)
    }

}