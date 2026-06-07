package investment.research.api.adapter.out.persistence.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

@Entity
@Table(name = "stock_snapshot")
class StockSnapshotEntity(
    @Id
    @Column(name = "id")
    var id: UUID? = null,

    @Column(name = "ticker", nullable = false, length = 10)
    var ticker: String = "",

    @Column(name = "snapshot_date", nullable = false)
    var snapshotDate: LocalDate = LocalDate.now(),

    @Column(name = "open_price", nullable = false, precision = 18, scale = 4)
    var openPrice: BigDecimal = BigDecimal.ZERO,

    @Column(name = "close_price", nullable = false, precision = 18, scale = 4)
    var closePrice: BigDecimal = BigDecimal.ZERO,

    @Column(name = "high_price", nullable = false, precision = 18, scale = 4)
    var highPrice: BigDecimal = BigDecimal.ZERO,

    @Column(name = "low_price", nullable = false, precision = 18, scale = 4)
    var lowPrice: BigDecimal = BigDecimal.ZERO,

    @Column(name = "volume", nullable = false)
    var volume: Long = 0,

    @Column(name = "provider", nullable = false, length = 50)
    var provider: String = "",

    @Column(name = "created_at", nullable = false)
    var createdAt: Instant = Instant.now(),
)
