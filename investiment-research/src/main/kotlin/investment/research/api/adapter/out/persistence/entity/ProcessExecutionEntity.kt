package investment.research.api.adapter.out.persistence.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

@Entity
@Table(name = "process_execution")
class ProcessExecutionEntity(
    @Id
    @Column(name = "id")
    var id: UUID? = null,

    @Column(name = "execution_date", nullable = false)
    var executionDate: LocalDate = LocalDate.now(),

    @Column(name = "status", nullable = false, length = 30)
    var status: String = "",

    @Column(name = "total_stocks", nullable = false)
    var totalStocks: Int = 0,

    @Column(name = "processed_stocks", nullable = false)
    var processedStocks: Int = 0,

    @Column(name = "failed_stocks", nullable = false)
    var failedStocks: Int = 0,

    @Column(name = "started_at", nullable = false)
    var startedAt: Instant = Instant.now(),

    @Column(name = "finished_at")
    var finishedAt: Instant? = null,

    @Column(name = "correlation_id", nullable = false, length = 100)
    var correlationId: String = "",

    @Column(name = "error_message", columnDefinition = "TEXT")
    var errorMessage: String? = null,
)
