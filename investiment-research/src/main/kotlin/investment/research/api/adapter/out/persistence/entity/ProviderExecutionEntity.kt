package investment.research.api.adapter.out.persistence.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "provider_execution")
class ProviderExecutionEntity(
    @Id
    @Column(name = "id")
    var id: UUID? = null,

    @Column(name = "process_execution_id", nullable = false)
    var processExecutionId: UUID = UUID.randomUUID(),

    @Column(name = "ticker", nullable = false, length = 10)
    var ticker: String = "",

    @Column(name = "provider", nullable = false, length = 50)
    var provider: String = "",

    @Column(name = "status", nullable = false, length = 20)
    var status: String = "",

    @Column(name = "response_time_ms", nullable = false)
    var responseTimeMs: Long = 0,

    @Column(name = "error_message", columnDefinition = "TEXT")
    var errorMessage: String? = null,

    @Column(name = "created_at", nullable = false)
    var createdAt: Instant = Instant.now(),
)
