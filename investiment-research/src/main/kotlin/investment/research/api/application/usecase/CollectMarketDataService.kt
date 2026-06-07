package investment.research.api.application.usecase

import investment.research.api.application.port.`in`.CollectMarketDataResult
import investment.research.api.application.port.`in`.CollectMarketDataUseCase
import investment.research.api.application.port.out.MarketDataCachePort
import investment.research.api.application.port.out.MetricsPort
import investment.research.api.application.port.out.MonitoredStocksPort
import investment.research.api.application.port.out.ProcessExecutionRepositoryPort
import investment.research.api.application.port.out.ProviderExecutionRepositoryPort
import investment.research.api.application.port.out.StockFeatureRepositoryPort
import investment.research.api.application.port.out.StockSnapshotRepositoryPort
import investment.research.api.domain.model.ProcessExecution
import investment.research.api.domain.model.ProcessStatus
import investment.research.api.domain.model.ProviderExecution
import investment.research.api.domain.model.ProviderExecutionStatus
import investment.research.api.domain.service.TechnicalIndicatorCalculator
import investment.research.api.domain.valueobject.SnapshotDate
import investment.research.api.domain.valueobject.Ticker
import investment.research.api.shared.logging.StructuredLogger
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

class CollectMarketDataService(
    private val monitoredStocksPort: MonitoredStocksPort,
    private val marketDataProviderChain: MarketDataProviderChain,
    private val snapshotRepository: StockSnapshotRepositoryPort,
    private val featureRepository: StockFeatureRepositoryPort,
    private val processExecutionRepository: ProcessExecutionRepositoryPort,
    private val providerExecutionRepository: ProviderExecutionRepositoryPort,
    private val cachePort: MarketDataCachePort,
    private val metricsPort: MetricsPort,
    private val indicatorCalculator: TechnicalIndicatorCalculator = TechnicalIndicatorCalculator(),
    private val structuredLogger: StructuredLogger,
) : CollectMarketDataUseCase {

    override fun execute(correlationId: String?): CollectMarketDataResult {
        val corrId = correlationId ?: UUID.randomUUID().toString()
        val today = LocalDate.now()
        val snapshotDate = SnapshotDate.today()
        val startTime = System.currentTimeMillis()

        structuredLogger.info(
            "Starting market data collection",
            mapOf("correlationId" to corrId, "executionDate" to today.toString()),
        )

        val existingProcess = processExecutionRepository.findByExecutionDate(today)
        if (existingProcess != null && existingProcess.status == ProcessStatus.COMPLETED) {
            structuredLogger.info(
                "Collection already completed for today, skipping",
                mapOf("correlationId" to corrId, "processExecutionId" to existingProcess.id.toString()),
            )
            return CollectMarketDataResult(
                processExecutionId = existingProcess.id!!,
                totalStocks = existingProcess.totalStocks,
                processedStocks = existingProcess.processedStocks,
                failedStocks = existingProcess.failedStocks,
                skippedStocks = existingProcess.totalStocks,
                status = ProcessStatus.COMPLETED.name,
            )
        }

        val tickers = monitoredStocksPort.getMonitoredTickers()
        var processExecution =
            existingProcess?.copy(status = ProcessStatus.RUNNING, correlationId = corrId)
                ?: ProcessExecution(
                    executionDate = today,
                    status = ProcessStatus.RUNNING,
                    totalStocks = tickers.size,
                    processedStocks = 0,
                    failedStocks = 0,
                    startedAt = Instant.now(),
                    correlationId = corrId,
                )
        processExecution = processExecutionRepository.save(processExecution)

        var processed = 0
        var failed = 0
        var skipped = 0

        tickers.forEach { ticker ->
            val stockStart = System.currentTimeMillis()
            try {
                if (snapshotRepository.existsByTickerAndDate(ticker, snapshotDate)) {
                    structuredLogger.info(
                        "Snapshot already exists, skipping ticker",
                        mapOf("correlationId" to corrId, "ticker" to ticker.value),
                    )
                    skipped++
                    processed++
                    return@forEach
                }

                val quote =
                    cachePort.get(ticker, snapshotDate)
                        ?: marketDataProviderChain.fetchWithFallback(ticker, snapshotDate, processExecution.id!!)
                            .also { cachePort.put(it) }

                val snapshot = snapshotRepository.save(quote.toSnapshot())
                metricsPort.recordRecordsSaved(1)

                val historical = snapshotRepository.findRecentHistory(ticker, HISTORY_LIMIT)
                val allSnapshots = (historical + snapshot).distinctBy { it.snapshotDate.toLocalDate() }

                if (!featureRepository.existsByTickerAndDate(ticker, snapshotDate)) {
                    val features =
                        indicatorCalculator.calculate(
                            ticker = ticker,
                            snapshotDate = snapshotDate,
                            historicalSnapshots = allSnapshots,
                            currentSnapshot = snapshot,
                        )
                    featureRepository.save(features)
                }

                processed++
                metricsPort.recordStockProcessingDuration(ticker, System.currentTimeMillis() - stockStart)
            } catch (ex: Exception) {
                failed++
                metricsPort.recordProcessingError(ticker)
                structuredLogger.error(
                    "Failed to process ticker",
                    mapOf("correlationId" to corrId, "ticker" to ticker.value, "error" to ex.message.orEmpty()),
                    ex,
                )
            }
        }

        processExecution =
            processExecutionRepository.save(processExecution.markCompleted(processed, failed))
        metricsPort.recordCollectionDuration(System.currentTimeMillis() - startTime)

        structuredLogger.info(
            "Market data collection finished",
            mapOf(
                "correlationId" to corrId,
                "processed" to processed.toString(),
                "failed" to failed.toString(),
                "skipped" to skipped.toString(),
                "status" to processExecution.status.name,
            ),
        )

        return CollectMarketDataResult(
            processExecutionId = processExecution.id!!,
            totalStocks = tickers.size,
            processedStocks = processed,
            failedStocks = failed,
            skippedStocks = skipped,
            status = processExecution.status.name,
        )
    }

    companion object {
        private const val HISTORY_LIMIT = 60
    }
}

class MarketDataProviderChain(
    private val providers: List<investment.research.api.application.port.out.MarketDataProviderPort>,
    private val providerExecutionRepository: ProviderExecutionRepositoryPort,
    private val metricsPort: MetricsPort,
    private val structuredLogger: StructuredLogger,
) {
    fun fetchWithFallback(
        ticker: Ticker,
        date: SnapshotDate,
        processExecutionId: UUID,
    ): investment.research.api.domain.model.MarketDataQuote {
        var lastException: Exception? = null

        providers.forEachIndexed { index, provider ->
            val start = System.currentTimeMillis()
            try {
                val quote = provider.fetchQuote(ticker, date)
                val responseTime = System.currentTimeMillis() - start
                metricsPort.recordProviderSuccess(provider.provider())
                metricsPort.recordProviderResponseTime(provider.provider(), responseTime)

                providerExecutionRepository.save(
                    ProviderExecution(
                        processExecutionId = processExecutionId,
                        ticker = ticker,
                        provider = provider.provider(),
                        status = if (index == 0) ProviderExecutionStatus.SUCCESS else ProviderExecutionStatus.FALLBACK,
                        responseTimeMs = responseTime,
                    ),
                )

                if (index > 0) {
                    structuredLogger.warn(
                        "Provider fallback succeeded",
                        mapOf(
                            "ticker" to ticker.value,
                            "provider" to provider.provider().name,
                            "attempt" to (index + 1).toString(),
                        ),
                    )
                }

                return quote
            } catch (ex: Exception) {
                lastException = ex
                val responseTime = System.currentTimeMillis() - start
                metricsPort.recordProviderFailure(provider.provider())
                metricsPort.recordProviderResponseTime(provider.provider(), responseTime)

                providerExecutionRepository.save(
                    ProviderExecution(
                        processExecutionId = processExecutionId,
                        ticker = ticker,
                        provider = provider.provider(),
                        status = ProviderExecutionStatus.FAILURE,
                        responseTimeMs = responseTime,
                        errorMessage = ex.message?.take(500),
                    ),
                )

                structuredLogger.warn(
                    "Provider failed, trying next",
                    mapOf(
                        "ticker" to ticker.value,
                        "provider" to provider.provider().name,
                        "error" to ex.message.orEmpty(),
                    ),
                )
            }
        }

        throw investment.research.api.domain.exception.MarketDataUnavailableException(
            ticker.value,
            lastException,
        )
    }
}
