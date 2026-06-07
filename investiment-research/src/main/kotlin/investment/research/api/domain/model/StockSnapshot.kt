package investment.research.api.domain.model

import investment.research.api.domain.valueobject.Price
import investment.research.api.domain.valueobject.Provider
import investment.research.api.domain.valueobject.SnapshotDate
import investment.research.api.domain.valueobject.Ticker
import investment.research.api.domain.valueobject.Volume
import java.time.Instant
import java.util.UUID

data class StockSnapshot(
    val id: UUID? = null,
    val ticker: Ticker,
    val snapshotDate: SnapshotDate,
    val openPrice: Price,
    val closePrice: Price,
    val highPrice: Price,
    val lowPrice: Price,
    val volume: Volume,
    val provider: Provider,
    val createdAt: Instant = Instant.now(),
) {
    fun dailyAmplitude(): Price {
        val amplitude = highPrice.toScaled().subtract(lowPrice.toScaled())
        return Price.of(amplitude)
    }

    fun dailyAmplitudePercentage(): java.math.BigDecimal {
        if (openPrice.toScaled() == java.math.BigDecimal.ZERO) return java.math.BigDecimal.ZERO
        return dailyAmplitude()
            .toScaled()
            .divide(openPrice.toScaled(), 6, java.math.RoundingMode.HALF_UP)
            .multiply(java.math.BigDecimal(100))
    }

    fun priceRange(): Price = Price.of(highPrice.toScaled().subtract(lowPrice.toScaled()))

    fun isComplete(): Boolean =
        openPrice.toScaled() > java.math.BigDecimal.ZERO &&
            closePrice.toScaled() > java.math.BigDecimal.ZERO &&
            volume.value > 0

    companion object {
        fun create(
            ticker: Ticker,
            snapshotDate: SnapshotDate,
            openPrice: Price,
            closePrice: Price,
            highPrice: Price,
            lowPrice: Price,
            volume: Volume,
            provider: Provider,
        ): StockSnapshot {
            require(highPrice.toScaled() >= lowPrice.toScaled()) {
                "High price must be >= low price for ${ticker.value}"
            }
            return StockSnapshot(
                ticker = ticker,
                snapshotDate = snapshotDate,
                openPrice = openPrice,
                closePrice = closePrice,
                highPrice = highPrice,
                lowPrice = lowPrice,
                volume = volume,
                provider = provider,
            )
        }
    }
}
