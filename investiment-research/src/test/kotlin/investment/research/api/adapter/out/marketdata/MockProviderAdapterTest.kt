package investment.research.api.adapter.out.marketdata

import investment.research.api.domain.valueobject.SnapshotDate
import investment.research.api.domain.valueobject.Ticker
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Test

class MockProviderAdapterTest {

    private val adapter = MockProviderAdapter()

    @Test
    fun `should return deterministic quote for ticker`() {
        val ticker = Ticker.ofUnsafe("PETR4")
        val date = SnapshotDate.today()

        val quote1 = adapter.fetchQuote(ticker, date)
        val quote2 = adapter.fetchQuote(ticker, date)

        assertEquals(quote1.closePrice, quote2.closePrice)
        assertNotNull(quote1.volume)
    }

    @Test
    fun `should return quote for all monitored tickers`() {
        val tickers = listOf("PETR4", "VALE3", "BBAS3", "ITUB4", "BBDC4", "WEGE3", "ABEV3", "EGIE3")
        tickers.forEach { symbol ->
            val quote = adapter.fetchQuote(Ticker.ofUnsafe(symbol), SnapshotDate.today())
            assertNotNull(quote.closePrice)
        }
    }
}
