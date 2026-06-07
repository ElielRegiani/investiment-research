package investment.research.api.shared.validation

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

class InputSanitizerTest {

    private val sanitizer = InputSanitizer()

    @Test
    fun `should sanitize ticker`() {
        assertEquals("PETR4", sanitizer.sanitizeTicker("  petr4  "))
    }

    @Test
    fun `should reject invalid date`() {
        assertThrows(IllegalArgumentException::class.java) {
            sanitizer.sanitizeDate("07-06-2026")
        }
    }
}
