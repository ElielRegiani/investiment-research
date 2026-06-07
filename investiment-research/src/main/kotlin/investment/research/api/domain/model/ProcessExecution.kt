package investment.research.api.domain.model

import java.time.Instant
import java.time.LocalDate
import java.util.UUID

enum class ProcessStatus {
    RUNNING,
    COMPLETED,
    FAILED,
    PARTIALLY_COMPLETED,
}

data class ProcessExecution(
    val id: UUID? = null,
    val executionDate: LocalDate,
    val status: ProcessStatus,
    val totalStocks: Int,
    val processedStocks: Int,
    val failedStocks: Int,
    val startedAt: Instant,
    val finishedAt: Instant? = null,
    val correlationId: String,
    val errorMessage: String? = null,
) {
    fun markCompleted(processed: Int, failed: Int): ProcessExecution {
        val status =
            when {
                failed == 0 -> ProcessStatus.COMPLETED
                processed == 0 -> ProcessStatus.FAILED
                else -> ProcessStatus.PARTIALLY_COMPLETED
            }
        return copy(
            status = status,
            processedStocks = processed,
            failedStocks = failed,
            finishedAt = Instant.now(),
        )
    }

    fun markFailed(error: String): ProcessExecution =
        copy(
            status = ProcessStatus.FAILED,
            finishedAt = Instant.now(),
            errorMessage = error,
        )

    fun durationMs(): Long? =
        finishedAt?.let { java.time.Duration.between(startedAt, it).toMillis() }
}
