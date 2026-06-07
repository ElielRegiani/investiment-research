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
@Table(name = "stock_feature")
class StockFeatureEntity(
    @Id
    @Column(name = "id")
    var id: UUID? = null,

    @Column(name = "ticker", nullable = false, length = 10)
    var ticker: String = "",

    @Column(name = "snapshot_date", nullable = false)
    var snapshotDate: LocalDate = LocalDate.now(),

    @Column(name = "sma_7", precision = 18, scale = 6)
    var sma7: BigDecimal? = null,

    @Column(name = "sma_30", precision = 18, scale = 6)
    var sma30: BigDecimal? = null,

    @Column(name = "ema_7", precision = 18, scale = 6)
    var ema7: BigDecimal? = null,

    @Column(name = "ema_30", precision = 18, scale = 6)
    var ema30: BigDecimal? = null,

    @Column(name = "return_7_days", precision = 18, scale = 6)
    var return7Days: BigDecimal? = null,

    @Column(name = "return_30_days", precision = 18, scale = 6)
    var return30Days: BigDecimal? = null,

    @Column(name = "volatility", precision = 18, scale = 6)
    var volatility: BigDecimal? = null,

    @Column(name = "daily_amplitude", precision = 18, scale = 6)
    var dailyAmplitude: BigDecimal? = null,

    @Column(name = "average_volume", precision = 18, scale = 6)
    var averageVolume: BigDecimal? = null,

    @Column(name = "created_at", nullable = false)
    var createdAt: Instant = Instant.now(),
)
