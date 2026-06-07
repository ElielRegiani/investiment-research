package investment.research.api.application.usecase

import investment.research.api.application.port.`in`.GetProcessExecutionsUseCase
import investment.research.api.application.port.`in`.GetStockFeaturesUseCase
import investment.research.api.application.port.`in`.GetStockHistoryUseCase
import investment.research.api.application.port.`in`.GetStockSnapshotUseCase
import investment.research.api.application.port.out.ProcessExecutionRepositoryPort
import investment.research.api.application.port.out.StockFeatureRepositoryPort
import investment.research.api.application.port.out.StockSnapshotRepositoryPort
import investment.research.api.domain.exception.FeatureNotFoundException
import investment.research.api.domain.exception.InvalidTickerException
import investment.research.api.domain.exception.SnapshotNotFoundException
import investment.research.api.domain.model.ProcessExecution
import investment.research.api.domain.model.StockFeature
import investment.research.api.domain.model.StockSnapshot
import investment.research.api.domain.valueobject.SnapshotDate
import investment.research.api.domain.valueobject.Ticker
import investment.research.api.shared.validation.InputSanitizer

class GetStockSnapshotService(
    private val snapshotRepository: StockSnapshotRepositoryPort,
    private val inputSanitizer: InputSanitizer,
) : GetStockSnapshotUseCase {
    override fun getLatest(ticker: String): StockSnapshot {
        val sanitized = inputSanitizer.sanitizeTicker(ticker)
        val tickerVo = try { Ticker.of(sanitized) } catch (_: Exception) { throw InvalidTickerException(ticker) }
        return snapshotRepository.findLatest(tickerVo)
            ?: throw SnapshotNotFoundException(sanitized)
    }
}

class GetStockHistoryService(
    private val snapshotRepository: StockSnapshotRepositoryPort,
    private val inputSanitizer: InputSanitizer,
) : GetStockHistoryUseCase {
    override fun getHistory(ticker: String, from: String, to: String): List<StockSnapshot> {
        val sanitized = inputSanitizer.sanitizeTicker(ticker)
        val tickerVo = try { Ticker.of(sanitized) } catch (_: Exception) { throw InvalidTickerException(ticker) }
        val fromDate = SnapshotDate.parse(inputSanitizer.sanitizeDate(from))
        val toDate = SnapshotDate.parse(inputSanitizer.sanitizeDate(to))

        if (fromDate.isAfter(toDate)) {
            throw IllegalArgumentException("'from' date must be before or equal to 'to' date")
        }

        return snapshotRepository.findHistory(tickerVo, fromDate, toDate)
    }
}

class GetStockFeaturesService(
    private val featureRepository: StockFeatureRepositoryPort,
    private val inputSanitizer: InputSanitizer,
) : GetStockFeaturesUseCase {
    override fun getLatestFeatures(ticker: String): StockFeature {
        val sanitized = inputSanitizer.sanitizeTicker(ticker)
        val tickerVo = try { Ticker.of(sanitized) } catch (_: Exception) { throw InvalidTickerException(ticker) }
        return featureRepository.findLatest(tickerVo)
            ?: throw FeatureNotFoundException(sanitized)
    }
}

class GetProcessExecutionsService(
    private val processExecutionRepository: ProcessExecutionRepositoryPort,
) : GetProcessExecutionsUseCase {
    override fun getExecutions(limit: Int): List<ProcessExecution> =
        processExecutionRepository.findAllOrderByStartedAtDesc(limit.coerceIn(1, 100))
}
