package investment.research.api.adapter.out.persistence.repository

import investment.research.api.adapter.out.persistence.entity.StockFeatureEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.time.LocalDate
import java.util.Optional
import java.util.UUID

@Repository
interface JpaStockFeatureRepository : JpaRepository<StockFeatureEntity, UUID> {
    fun findFirstByTickerOrderBySnapshotDateDesc(ticker: String): Optional<StockFeatureEntity>

    fun findByTickerAndSnapshotDate(ticker: String, snapshotDate: LocalDate): Optional<StockFeatureEntity>

    fun existsByTickerAndSnapshotDate(ticker: String, snapshotDate: LocalDate): Boolean
}
