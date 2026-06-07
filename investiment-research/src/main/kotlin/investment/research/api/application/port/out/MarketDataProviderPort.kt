package investment.research.api.application.port.out

import investment.research.api.domain.model.MarketDataQuote
import investment.research.api.domain.valueobject.Provider
import investment.research.api.domain.valueobject.SnapshotDate
import investment.research.api.domain.valueobject.Ticker

interface MarketDataProviderPort {
    fun provider(): Provider

    fun fetchQuote(ticker: Ticker, date: SnapshotDate): MarketDataQuote
}
