package investment.research.api.adapter.out.persistence.repository

import investment.research.api.adapter.out.persistence.entity.StockSnapshotEntity
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import java.time.LocalDate
import java.util.Optional
import java.util.UUID

@Repository
interface JpaStockSnapshotRepository : JpaRepository<StockSnapshotEntity, UUID> {
    fun findFirstByTickerOrderBySnapshotDateDesc(ticker: String): Optional<StockSnapshotEntity>

    fun findByTickerAndSnapshotDate(ticker: String, snapshotDate: LocalDate): Optional<StockSnapshotEntity>

    fun existsByTickerAndSnapshotDate(ticker: String, snapshotDate: LocalDate): Boolean

    @Query(
        """
        SELECT s FROM StockSnapshotEntity s
        WHERE s.ticker = :ticker AND s.snapshotDate BETWEEN :from AND :to
        ORDER BY s.snapshotDate ASC
        """,
    )
    fun findHistory(ticker: String, from: LocalDate, to: LocalDate): List<StockSnapshotEntity>

    fun findByTickerOrderBySnapshotDateDesc(ticker: String, pageable: Pageable): List<StockSnapshotEntity>
}
