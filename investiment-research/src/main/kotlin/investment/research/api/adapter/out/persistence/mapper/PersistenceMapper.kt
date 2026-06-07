package investment.research.api.adapter.out.persistence.mapper

import investment.research.api.adapter.out.persistence.entity.ProcessExecutionEntity
import investment.research.api.adapter.out.persistence.entity.ProviderExecutionEntity
import investment.research.api.adapter.out.persistence.entity.StockFeatureEntity
import investment.research.api.adapter.out.persistence.entity.StockSnapshotEntity
import investment.research.api.domain.model.ProcessExecution
import investment.research.api.domain.model.ProcessStatus
import investment.research.api.domain.model.ProviderExecution
import investment.research.api.domain.model.ProviderExecutionStatus
import investment.research.api.domain.model.StockFeature
import investment.research.api.domain.model.StockSnapshot
import investment.research.api.domain.valueobject.Price
import investment.research.api.domain.valueobject.Provider
import investment.research.api.domain.valueobject.SnapshotDate
import investment.research.api.domain.valueobject.Ticker
import investment.research.api.domain.valueobject.Volume
import org.springframework.stereotype.Component
import java.util.UUID

@Component
class PersistenceMapper {
    fun toEntity(domain: StockSnapshot): StockSnapshotEntity =
        StockSnapshotEntity(
            id = domain.id ?: UUID.randomUUID(),
            ticker = domain.ticker.value,
            snapshotDate = domain.snapshotDate.toLocalDate(),
            openPrice = domain.openPrice.toScaled(),
            closePrice = domain.closePrice.toScaled(),
            highPrice = domain.highPrice.toScaled(),
            lowPrice = domain.lowPrice.toScaled(),
            volume = domain.volume.value,
            provider = domain.provider.name,
            createdAt = domain.createdAt,
        )

    fun toDomain(entity: StockSnapshotEntity): StockSnapshot =
        StockSnapshot(
            id = entity.id,
            ticker = Ticker.ofUnsafe(entity.ticker),
            snapshotDate = SnapshotDate.of(entity.snapshotDate),
            openPrice = Price.of(entity.openPrice),
            closePrice = Price.of(entity.closePrice),
            highPrice = Price.of(entity.highPrice),
            lowPrice = Price.of(entity.lowPrice),
            volume = Volume.of(entity.volume),
            provider = Provider.valueOf(entity.provider),
            createdAt = entity.createdAt,
        )

    fun toEntity(domain: StockFeature): StockFeatureEntity =
        StockFeatureEntity(
            id = domain.id ?: UUID.randomUUID(),
            ticker = domain.ticker.value,
            snapshotDate = domain.snapshotDate.toLocalDate(),
            sma7 = domain.sma7,
            sma30 = domain.sma30,
            ema7 = domain.ema7,
            ema30 = domain.ema30,
            return7Days = domain.return7Days,
            return30Days = domain.return30Days,
            volatility = domain.volatility,
            dailyAmplitude = domain.dailyAmplitude,
            averageVolume = domain.averageVolume,
            createdAt = domain.createdAt,
        )

    fun toDomain(entity: StockFeatureEntity): StockFeature =
        StockFeature(
            id = entity.id,
            ticker = Ticker.ofUnsafe(entity.ticker),
            snapshotDate = SnapshotDate.of(entity.snapshotDate),
            sma7 = entity.sma7,
            sma30 = entity.sma30,
            ema7 = entity.ema7,
            ema30 = entity.ema30,
            return7Days = entity.return7Days,
            return30Days = entity.return30Days,
            volatility = entity.volatility,
            dailyAmplitude = entity.dailyAmplitude,
            averageVolume = entity.averageVolume,
            createdAt = entity.createdAt,
        )

    fun toEntity(domain: ProcessExecution): ProcessExecutionEntity =
        ProcessExecutionEntity(
            id = domain.id ?: UUID.randomUUID(),
            executionDate = domain.executionDate,
            status = domain.status.name,
            totalStocks = domain.totalStocks,
            processedStocks = domain.processedStocks,
            failedStocks = domain.failedStocks,
            startedAt = domain.startedAt,
            finishedAt = domain.finishedAt,
            correlationId = domain.correlationId,
            errorMessage = domain.errorMessage,
        )

    fun toDomain(entity: ProcessExecutionEntity): ProcessExecution =
        ProcessExecution(
            id = entity.id,
            executionDate = entity.executionDate,
            status = ProcessStatus.valueOf(entity.status),
            totalStocks = entity.totalStocks,
            processedStocks = entity.processedStocks,
            failedStocks = entity.failedStocks,
            startedAt = entity.startedAt,
            finishedAt = entity.finishedAt,
            correlationId = entity.correlationId,
            errorMessage = entity.errorMessage,
        )

    fun toEntity(domain: ProviderExecution): ProviderExecutionEntity =
        ProviderExecutionEntity(
            id = domain.id ?: UUID.randomUUID(),
            processExecutionId = domain.processExecutionId,
            ticker = domain.ticker.value,
            provider = domain.provider.name,
            status = domain.status.name,
            responseTimeMs = domain.responseTimeMs,
            errorMessage = domain.errorMessage,
            createdAt = domain.createdAt,
        )

    fun toDomain(entity: ProviderExecutionEntity): ProviderExecution =
        ProviderExecution(
            id = entity.id,
            processExecutionId = entity.processExecutionId,
            ticker = Ticker.ofUnsafe(entity.ticker),
            provider = Provider.valueOf(entity.provider),
            status = ProviderExecutionStatus.valueOf(entity.status),
            responseTimeMs = entity.responseTimeMs,
            errorMessage = entity.errorMessage,
            createdAt = entity.createdAt,
        )
}
