import com.codenytra.amme.clueguard.utils.passwordGenerator
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PasswordGeneratorTest {
    @Test
    fun hasRequestedLengthAndAllGroups() {
        repeat(200) {
            val password = passwordGenerator(16)
            assertEquals(16, password.length)
            assertTrue(password.any { it.isLowerCase() })
            assertTrue(password.any { it.isUpperCase() })
            assertTrue(password.any { it.isDigit() })
            assertTrue(password.any { it in "!@#$%&*" })
        }
    }

    @Test
    fun doesNotRepeat() {
        val passwords = List(200) { passwordGenerator() }
        assertEquals(passwords.size, passwords.toSet().size)
    }
}
