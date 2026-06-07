package investment.research.api.configuration

import investment.research.api.application.port.`in`.CollectMarketDataUseCase
import investment.research.api.application.port.`in`.GetProcessExecutionsUseCase
import investment.research.api.application.port.`in`.GetStockFeaturesUseCase
import investment.research.api.application.port.`in`.GetStockHistoryUseCase
import investment.research.api.application.port.`in`.GetStockSnapshotUseCase
import investment.research.api.application.port.out.MarketDataProviderPort
import investment.research.api.application.port.out.MetricsPort
import investment.research.api.application.port.out.MonitoredStocksPort
import investment.research.api.application.port.out.ProcessExecutionRepositoryPort
import investment.research.api.application.port.out.ProviderExecutionRepositoryPort
import investment.research.api.application.usecase.CollectMarketDataService
import investment.research.api.application.usecase.GetProcessExecutionsService
import investment.research.api.application.usecase.GetStockFeaturesService
import investment.research.api.application.usecase.GetStockHistoryService
import investment.research.api.application.usecase.GetStockSnapshotService
import investment.research.api.application.usecase.MarketDataProviderChain
import investment.research.api.domain.valueobject.Ticker
import investment.research.api.shared.logging.StructuredLogger
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@ConfigurationProperties(prefix = "market")
data class MarketProperties(
    val cron: String = "0 0 18 * * *",
    val stocks: List<String> = emptyList(),
)

@Configuration
class ApplicationConfiguration {

    @Bean
    fun structuredLogger(): StructuredLogger = StructuredLogger()

    @Bean
    fun monitoredStocksPort(marketProperties: MarketProperties): MonitoredStocksPort =
        MonitoredStocksPort {
            marketProperties.stocks.map { Ticker.ofUnsafe(it) }
        }

    @Bean
    fun marketDataProviderChain(
        providers: List<MarketDataProviderPort>,
        providerExecutionRepository: ProviderExecutionRepositoryPort,
        metricsPort: MetricsPort,
        structuredLogger: StructuredLogger,
    ): MarketDataProviderChain {
        val orderedProviders = providers.sortedBy { PROVIDER_ORDER[it.provider()] ?: Int.MAX_VALUE }
        return MarketDataProviderChain(orderedProviders, providerExecutionRepository, metricsPort, structuredLogger)
    }

    @Bean
    fun collectMarketDataUseCase(
        monitoredStocksPort: MonitoredStocksPort,
        marketDataProviderChain: MarketDataProviderChain,
        snapshotRepository: investment.research.api.application.port.out.StockSnapshotRepositoryPort,
        featureRepository: investment.research.api.application.port.out.StockFeatureRepositoryPort,
        processExecutionRepository: ProcessExecutionRepositoryPort,
        providerExecutionRepository: ProviderExecutionRepositoryPort,
        cachePort: investment.research.api.application.port.out.MarketDataCachePort,
        metricsPort: MetricsPort,
        structuredLogger: StructuredLogger,
    ): CollectMarketDataUseCase =
        CollectMarketDataService(
            monitoredStocksPort,
            marketDataProviderChain,
            snapshotRepository,
            featureRepository,
            processExecutionRepository,
            providerExecutionRepository,
            cachePort,
            metricsPort,
            structuredLogger = structuredLogger,
        )

    @Bean
    fun getStockSnapshotUseCase(
        snapshotRepository: investment.research.api.application.port.out.StockSnapshotRepositoryPort,
        inputSanitizer: investment.research.api.shared.validation.InputSanitizer,
    ): GetStockSnapshotUseCase = GetStockSnapshotService(snapshotRepository, inputSanitizer)

    @Bean
    fun getStockHistoryUseCase(
        snapshotRepository: investment.research.api.application.port.out.StockSnapshotRepositoryPort,
        inputSanitizer: investment.research.api.shared.validation.InputSanitizer,
    ): GetStockHistoryUseCase = GetStockHistoryService(snapshotRepository, inputSanitizer)

    @Bean
    fun getStockFeaturesUseCase(
        featureRepository: investment.research.api.application.port.out.StockFeatureRepositoryPort,
        inputSanitizer: investment.research.api.shared.validation.InputSanitizer,
    ): GetStockFeaturesUseCase = GetStockFeaturesService(featureRepository, inputSanitizer)

    @Bean
    fun getProcessExecutionsUseCase(
        processExecutionRepository: ProcessExecutionRepositoryPort,
    ): GetProcessExecutionsUseCase = GetProcessExecutionsService(processExecutionRepository)

    companion object {
        private val PROVIDER_ORDER =
            mapOf(
                investment.research.api.domain.valueobject.Provider.YAHOO_FINANCE to 1,
                investment.research.api.domain.valueobject.Provider.ALPHA_VANTAGE to 2,
                investment.research.api.domain.valueobject.Provider.MOCK to 3,
            )
    }
}

@Configuration
@org.springframework.boot.context.properties.EnableConfigurationProperties(MarketProperties::class)
class PropertiesConfig
