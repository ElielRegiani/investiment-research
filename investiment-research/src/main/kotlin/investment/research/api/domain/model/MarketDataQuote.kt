package investment.research.api.domain.model

import investment.research.api.domain.valueobject.Price
import investment.research.api.domain.valueobject.Provider
import investment.research.api.domain.valueobject.SnapshotDate
import investment.research.api.domain.valueobject.Ticker
import investment.research.api.domain.valueobject.Volume

data class MarketDataQuote(
    val ticker: Ticker,
    val snapshotDate: SnapshotDate,
    val openPrice: Price,
    val closePrice: Price,
    val highPrice: Price,
    val lowPrice: Price,
    val volume: Volume,
    val provider: Provider,
) {
    fun toSnapshot(): StockSnapshot =
        StockSnapshot.create(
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
