package investment.research.api.application.port.out

import investment.research.api.domain.model.MarketDataQuote
import investment.research.api.domain.valueobject.SnapshotDate
import investment.research.api.domain.valueobject.Ticker

interface MarketDataCachePort {
    fun get(ticker: Ticker, date: SnapshotDate): MarketDataQuote?

    fun put(quote: MarketDataQuote)

    fun invalidate(ticker: Ticker, date: SnapshotDate)
}
