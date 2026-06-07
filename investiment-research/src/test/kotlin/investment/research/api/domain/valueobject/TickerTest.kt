package investment.research.api.domain.valueobject

import investment.research.api.domain.exception.InvalidTickerException
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

class TickerTest {

    @Test
    fun `should create valid ticker`() {
        val ticker = Ticker.of("petr4")
        assertEquals("PETR4", ticker.value)
    }

    @Test
    fun `should reject invalid ticker`() {
        assertThrows(InvalidTickerException::class.java) {
            Ticker.of("INVALID")
        }
    }
}
