package investment.research.api.domain.model

import investment.research.api.domain.valueobject.SnapshotDate
import investment.research.api.domain.valueobject.Ticker
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

data class StockFeature(
    val id: UUID? = null,
    val ticker: Ticker,
    val snapshotDate: SnapshotDate,
    val sma7: BigDecimal?,
    val sma30: BigDecimal?,
    val ema7: BigDecimal?,
    val ema30: BigDecimal?,
    val return7Days: BigDecimal?,
    val return30Days: BigDecimal?,
    val volatility: BigDecimal?,
    val dailyAmplitude: BigDecimal?,
    val averageVolume: BigDecimal?,
    val createdAt: Instant = Instant.now(),
) {
    fun hasMinimumFeatures(): Boolean = sma7 != null && return7Days != null

    fun isReadyForMl(): Boolean =
        listOf(sma7, sma30, ema7, ema30, return7Days, return30Days, volatility, dailyAmplitude, averageVolume)
            .all { it != null }
}
