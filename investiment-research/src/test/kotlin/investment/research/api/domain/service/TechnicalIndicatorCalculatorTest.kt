package investment.research.api.domain.service

import investment.research.api.domain.model.StockSnapshot
import investment.research.api.domain.valueobject.Price
import investment.research.api.domain.valueobject.Provider
import investment.research.api.domain.valueobject.SnapshotDate
import investment.research.api.domain.valueobject.Ticker
import investment.research.api.domain.valueobject.Volume
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import java.time.LocalDate

class TechnicalIndicatorCalculatorTest {

    private val calculator = TechnicalIndicatorCalculator()
    private val ticker = Ticker.ofUnsafe("PETR4")

    @Test
    fun `should calculate SMA and EMA with sufficient history`() {
        val snapshots = buildSnapshots(35, basePrice = 100.0)
        val current = snapshots.last()

        val features = calculator.calculate(ticker, current.snapshotDate, snapshots, current)

        assertNotNull(features.sma7)
        assertNotNull(features.sma30)
        assertNotNull(features.ema7)
        assertNotNull(features.ema30)
        assertNotNull(features.return7Days)
        assertNotNull(features.return30Days)
        assertNotNull(features.volatility)
        assertNotNull(features.dailyAmplitude)
        assertNotNull(features.averageVolume)
    }

    @Test
    fun `should return null indicators when insufficient history`() {
        val snapshots = buildSnapshots(3, basePrice = 50.0)
        val current = snapshots.last()

        val features = calculator.calculate(ticker, current.snapshotDate, snapshots, current)

        assertNull(features.sma30)
        assertNull(features.return30Days)
    }

    @Test
    fun `should calculate daily amplitude from current snapshot`() {
        val snapshot =
            StockSnapshot.create(
                ticker = ticker,
                snapshotDate = SnapshotDate.today(),
                openPrice = Price.of(100.0),
                closePrice = Price.of(105.0),
                highPrice = Price.of(110.0),
                lowPrice = Price.of(95.0),
                volume = Volume.of(1_000_000),
                provider = Provider.MOCK,
            )

        val features = calculator.calculate(ticker, snapshot.snapshotDate, listOf(snapshot), snapshot)

        assertEquals(BigDecimal("15.000000"), features.dailyAmplitude)
    }

    private fun buildSnapshots(count: Int, basePrice: Double): List<StockSnapshot> {
        val startDate = LocalDate.now().minusDays(count.toLong() - 1)
        return (0 until count).map { i ->
            val price = basePrice + i * 0.5
            StockSnapshot.create(
                ticker = ticker,
                snapshotDate = SnapshotDate.of(startDate.plusDays(i.toLong())),
                openPrice = Price.of(price),
                closePrice = Price.of(price + 0.2),
                highPrice = Price.of(price + 1.0),
                lowPrice = Price.of(price - 0.5),
                volume = Volume.of(1_000_000L + i * 10_000),
                provider = Provider.MOCK,
            )
        }
    }
}
