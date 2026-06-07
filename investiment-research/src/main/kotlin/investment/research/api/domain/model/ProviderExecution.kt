package investment.research.api.domain.model

import investment.research.api.domain.valueobject.Provider
import investment.research.api.domain.valueobject.Ticker
import java.time.Instant
import java.util.UUID

enum class ProviderExecutionStatus {
    SUCCESS,
    FAILURE,
    FALLBACK,
}

data class ProviderExecution(
    val id: UUID? = null,
    val processExecutionId: UUID,
    val ticker: Ticker,
    val provider: Provider,
    val status: ProviderExecutionStatus,
    val responseTimeMs: Long,
    val errorMessage: String? = null,
    val createdAt: Instant = Instant.now(),
)
