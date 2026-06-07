package investment.research.api.application.port.out

import investment.research.api.domain.model.StockFeature
import investment.research.api.domain.valueobject.SnapshotDate
import investment.research.api.domain.valueobject.Ticker

interface StockFeatureRepositoryPort {
    fun save(feature: StockFeature): StockFeature

    fun findLatest(ticker: Ticker): StockFeature?

    fun findByTickerAndDate(ticker: Ticker, date: SnapshotDate): StockFeature?

    fun existsByTickerAndDate(ticker: Ticker, date: SnapshotDate): Boolean
}
