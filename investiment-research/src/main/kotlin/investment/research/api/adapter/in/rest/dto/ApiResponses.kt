package investment.research.api.adapter.`in`.rest.dto

import investment.research.api.domain.model.ProcessExecution
import investment.research.api.domain.model.StockFeature
import investment.research.api.domain.model.StockSnapshot
import java.math.BigDecimal
import java.time.Instant

data class StockSnapshotResponse(
    val ticker: String,
    val snapshotDate: String,
    val openPrice: BigDecimal,
    val closePrice: BigDecimal,
    val highPrice: BigDecimal,
    val lowPrice: BigDecimal,
    val volume: Long,
    val provider: String,
    val createdAt: Instant,
) {
    companion object {
        fun from(snapshot: StockSnapshot) =
            StockSnapshotResponse(
                ticker = snapshot.ticker.value,
                snapshotDate = snapshot.snapshotDate.toString(),
                openPrice = snapshot.openPrice.toScaled(),
                closePrice = snapshot.closePrice.toScaled(),
                highPrice = snapshot.highPrice.toScaled(),
                lowPrice = snapshot.lowPrice.toScaled(),
                volume = snapshot.volume.value,
                provider = snapshot.provider.displayName,
                createdAt = snapshot.createdAt,
            )
    }
}

data class StockFeatureResponse(
    val ticker: String,
    val snapshotDate: String,
    val sma7: BigDecimal?,
    val sma30: BigDecimal?,
    val ema7: BigDecimal?,
    val ema30: BigDecimal?,
    val return7Days: BigDecimal?,
    val return30Days: BigDecimal?,
    val volatility: BigDecimal?,
    val dailyAmplitude: BigDecimal?,
    val averageVolume: BigDecimal?,
    val mlReady: Boolean,
    val createdAt: Instant,
) {
    companion object {
        fun from(feature: StockFeature) =
            StockFeatureResponse(
                ticker = feature.ticker.value,
                snapshotDate = feature.snapshotDate.toString(),
                sma7 = feature.sma7,
                sma30 = feature.sma30,
                ema7 = feature.ema7,
                ema30 = feature.ema30,
                return7Days = feature.return7Days,
                return30Days = feature.return30Days,
                volatility = feature.volatility,
                dailyAmplitude = feature.dailyAmplitude,
                averageVolume = feature.averageVolume,
                mlReady = feature.isReadyForMl(),
                createdAt = feature.createdAt,
            )
    }
}

data class ProcessExecutionResponse(
    val id: String,
    val executionDate: String,
    val status: String,
    val totalStocks: Int,
    val processedStocks: Int,
    val failedStocks: Int,
    val startedAt: Instant,
    val finishedAt: Instant?,
    val correlationId: String,
    val durationMs: Long?,
) {
    companion object {
        fun from(execution: ProcessExecution) =
            ProcessExecutionResponse(
                id = execution.id.toString(),
                executionDate = execution.executionDate.toString(),
                status = execution.status.name,
                totalStocks = execution.totalStocks,
                processedStocks = execution.processedStocks,
                failedStocks = execution.failedStocks,
                startedAt = execution.startedAt,
                finishedAt = execution.finishedAt,
                correlationId = execution.correlationId,
                durationMs = execution.durationMs(),
            )
    }
}

data class ErrorResponse(
    val timestamp: Instant = Instant.now(),
    val status: Int,
    val error: String,
    val message: String,
    val path: String,
    val correlationId: String? = null,
)
