package investment.research.api.domain.model

import investment.research.api.domain.valueobject.Price
import investment.research.api.domain.valueobject.Provider
import investment.research.api.domain.valueobject.SnapshotDate
import investment.research.api.domain.valueobject.Ticker
import investment.research.api.domain.valueobject.Volume
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.math.BigDecimal

class StockSnapshotTest {

    @Test
    fun `should calculate daily amplitude percentage`() {
        val snapshot =
            StockSnapshot.create(
                ticker = Ticker.ofUnsafe("PETR4"),
                snapshotDate = SnapshotDate.today(),
                openPrice = Price.of(100.0),
                closePrice = Price.of(102.0),
                highPrice = Price.of(110.0),
                lowPrice = Price.of(90.0),
                volume = Volume.of(5_000_000),
                provider = Provider.MOCK,
            )

        assertEquals(BigDecimal("20.000000"), snapshot.dailyAmplitudePercentage())
        assertTrue(snapshot.isComplete())
    }
}
