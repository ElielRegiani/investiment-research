package investment.research.api.adapter.out.persistence

import investment.research.api.adapter.out.persistence.mapper.PersistenceMapper
import investment.research.api.adapter.out.persistence.repository.JpaStockFeatureRepository
import investment.research.api.application.port.out.StockFeatureRepositoryPort
import investment.research.api.domain.model.StockFeature
import investment.research.api.domain.valueobject.SnapshotDate
import investment.research.api.domain.valueobject.Ticker
import org.springframework.stereotype.Component

@Component
class StockFeatureRepositoryAdapter(
    private val repository: JpaStockFeatureRepository,
    private val mapper: PersistenceMapper,
) : StockFeatureRepositoryPort {

    override fun save(feature: StockFeature): StockFeature {
        val entity = mapper.toEntity(feature)
        return mapper.toDomain(repository.save(entity))
    }

    override fun findLatest(ticker: Ticker): StockFeature? =
        repository.findFirstByTickerOrderBySnapshotDateDesc(ticker.value)
            .map { mapper.toDomain(it) }
            .orElse(null)

    override fun findByTickerAndDate(ticker: Ticker, date: SnapshotDate): StockFeature? =
        repository.findByTickerAndSnapshotDate(ticker.value, date.toLocalDate())
            .map { mapper.toDomain(it) }
            .orElse(null)

    override fun existsByTickerAndDate(ticker: Ticker, date: SnapshotDate): Boolean =
        repository.existsByTickerAndSnapshotDate(ticker.value, date.toLocalDate())
}
