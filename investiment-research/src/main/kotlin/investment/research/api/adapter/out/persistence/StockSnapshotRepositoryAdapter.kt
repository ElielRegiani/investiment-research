package investment.research.api.adapter.out.persistence

import investment.research.api.adapter.out.persistence.mapper.PersistenceMapper
import investment.research.api.adapter.out.persistence.repository.JpaStockSnapshotRepository
import investment.research.api.application.port.out.StockSnapshotRepositoryPort
import investment.research.api.domain.exception.DuplicateSnapshotException
import investment.research.api.domain.model.StockSnapshot
import investment.research.api.domain.valueobject.SnapshotDate
import investment.research.api.domain.valueobject.Ticker
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Component
import java.util.UUID

@Component
class StockSnapshotRepositoryAdapter(
    private val repository: JpaStockSnapshotRepository,
    private val mapper: PersistenceMapper,
) : StockSnapshotRepositoryPort {

    override fun save(snapshot: StockSnapshot): StockSnapshot {
        return try {
            val entity = mapper.toEntity(snapshot)
            mapper.toDomain(repository.save(entity))
        } catch (ex: DataIntegrityViolationException) {
            throw DuplicateSnapshotException(snapshot.ticker.value, snapshot.snapshotDate.toString())
        }
    }

    override fun findLatest(ticker: Ticker): StockSnapshot? =
        repository.findFirstByTickerOrderBySnapshotDateDesc(ticker.value)
            .map { mapper.toDomain(it) }
            .orElse(null)

    override fun findByTickerAndDate(ticker: Ticker, date: SnapshotDate): StockSnapshot? =
        repository.findByTickerAndSnapshotDate(ticker.value, date.toLocalDate())
            .map { mapper.toDomain(it) }
            .orElse(null)

    override fun findHistory(ticker: Ticker, from: SnapshotDate, to: SnapshotDate): List<StockSnapshot> =
        repository.findHistory(ticker.value, from.toLocalDate(), to.toLocalDate())
            .map { mapper.toDomain(it) }

    override fun findRecentHistory(ticker: Ticker, limit: Int): List<StockSnapshot> =
        repository.findByTickerOrderBySnapshotDateDesc(ticker.value, PageRequest.of(0, limit))
            .map { mapper.toDomain(it) }

    override fun existsByTickerAndDate(ticker: Ticker, date: SnapshotDate): Boolean =
        repository.existsByTickerAndSnapshotDate(ticker.value, date.toLocalDate())

    override fun findById(id: UUID): StockSnapshot? =
        repository.findById(id).map { mapper.toDomain(it) }.orElse(null)
}
