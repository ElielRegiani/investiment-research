package investment.research.api.application.port.out

import investment.research.api.domain.model.StockSnapshot
import investment.research.api.domain.valueobject.SnapshotDate
import investment.research.api.domain.valueobject.Ticker
import java.util.UUID

interface StockSnapshotRepositoryPort {
    fun save(snapshot: StockSnapshot): StockSnapshot

    fun findLatest(ticker: Ticker): StockSnapshot?

    fun findByTickerAndDate(ticker: Ticker, date: SnapshotDate): StockSnapshot?

    fun findHistory(ticker: Ticker, from: SnapshotDate, to: SnapshotDate): List<StockSnapshot>

    fun findRecentHistory(ticker: Ticker, limit: Int): List<StockSnapshot>

    fun existsByTickerAndDate(ticker: Ticker, date: SnapshotDate): Boolean

    fun findById(id: UUID): StockSnapshot?
}
