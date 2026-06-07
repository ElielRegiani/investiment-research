package investment.research.api.application.usecase

import investment.research.api.application.port.out.MarketDataCachePort
import investment.research.api.application.port.out.MarketDataProviderPort
import investment.research.api.application.port.out.MetricsPort
import investment.research.api.application.port.out.MonitoredStocksPort
import investment.research.api.application.port.out.ProcessExecutionRepositoryPort
import investment.research.api.application.port.out.ProviderExecutionRepositoryPort
import investment.research.api.application.port.out.StockFeatureRepositoryPort
import investment.research.api.application.port.out.StockSnapshotRepositoryPort
import investment.research.api.domain.model.MarketDataQuote
import investment.research.api.domain.model.ProcessExecution
import investment.research.api.domain.model.ProcessStatus
import investment.research.api.domain.model.ProviderExecution
import investment.research.api.domain.model.StockFeature
import investment.research.api.domain.model.StockSnapshot
import investment.research.api.domain.valueobject.Price
import investment.research.api.domain.valueobject.Provider
import investment.research.api.domain.valueobject.SnapshotDate
import investment.research.api.domain.valueobject.Ticker
import investment.research.api.domain.valueobject.Volume
import investment.research.api.shared.logging.StructuredLogger
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.time.LocalDate
import java.util.UUID

class CollectMarketDataServiceTest {

    private lateinit var monitoredStocksPort: MonitoredStocksPort
    private lateinit var marketDataProviderChain: MarketDataProviderChain
    private lateinit var snapshotRepository: StockSnapshotRepositoryPort
    private lateinit var featureRepository: StockFeatureRepositoryPort
    private lateinit var processExecutionRepository: ProcessExecutionRepositoryPort
    private lateinit var providerExecutionRepository: ProviderExecutionRepositoryPort
    private lateinit var cachePort: MarketDataCachePort
    private lateinit var metricsPort: MetricsPort
    private lateinit var service: CollectMarketDataService

    private val ticker = Ticker.ofUnsafe("PETR4")
    private val today = SnapshotDate.today()

    @BeforeEach
    fun setUp() {
        monitoredStocksPort = mock()
        snapshotRepository = mock()
        featureRepository = mock()
        processExecutionRepository = mock()
        providerExecutionRepository = mock()
        cachePort = mock()
        metricsPort = mock()

        val mockProvider =
            object : MarketDataProviderPort {
                override fun provider() = Provider.MOCK

                override fun fetchQuote(ticker: Ticker, date: SnapshotDate) =
                    MarketDataQuote(
                        ticker = ticker,
                        snapshotDate = date,
                        openPrice = Price.of(38.0),
                        closePrice = Price.of(39.0),
                        highPrice = Price.of(40.0),
                        lowPrice = Price.of(37.0),
                        volume = Volume.of(1_000_000),
                        provider = Provider.MOCK,
                    )
            }

        marketDataProviderChain =
            MarketDataProviderChain(
                listOf(mockProvider),
                providerExecutionRepository,
                metricsPort,
                StructuredLogger(),
            )

        service =
            CollectMarketDataService(
                monitoredStocksPort,
                marketDataProviderChain,
                snapshotRepository,
                featureRepository,
                processExecutionRepository,
                providerExecutionRepository,
                cachePort,
                metricsPort,
                structuredLogger = StructuredLogger(),
            )
    }

    @Test
    fun `should collect market data for all monitored stocks`() {
        whenever(monitoredStocksPort.getMonitoredTickers()).thenReturn(listOf(ticker))
        whenever(processExecutionRepository.findByExecutionDate(LocalDate.now())).thenReturn(null)
        whenever(processExecutionRepository.save(any())).thenAnswer { invocation ->
            val exec = invocation.arguments[0] as ProcessExecution
            exec.copy(id = UUID.randomUUID())
        }
        whenever(snapshotRepository.existsByTickerAndDate(ticker, today)).thenReturn(false)
        whenever(cachePort.get(ticker, today)).thenReturn(null)
        whenever(snapshotRepository.save(any())).thenAnswer { invocation ->
            val snap = invocation.arguments[0] as StockSnapshot
            snap.copy(id = UUID.randomUUID())
        }
        whenever(snapshotRepository.findRecentHistory(ticker, 60)).thenReturn(emptyList())
        whenever(featureRepository.existsByTickerAndDate(ticker, today)).thenReturn(false)
        whenever(featureRepository.save(any())).thenAnswer { invocation ->
            invocation.arguments[0] as StockFeature
        }
        whenever(providerExecutionRepository.save(any())).thenAnswer { invocation ->
            val pe = invocation.arguments[0] as ProviderExecution
            pe.copy(id = UUID.randomUUID())
        }

        val result = service.execute("test-correlation-id")

        assertEquals(1, result.processedStocks)
        assertEquals(0, result.failedStocks)
        assertEquals(ProcessStatus.COMPLETED.name, result.status)
        verify(snapshotRepository).save(any())
        verify(featureRepository).save(any())
    }

    @Test
    fun `should skip when snapshot already exists for today`() {
        whenever(monitoredStocksPort.getMonitoredTickers()).thenReturn(listOf(ticker))
        whenever(processExecutionRepository.findByExecutionDate(LocalDate.now())).thenReturn(null)
        whenever(processExecutionRepository.save(any())).thenAnswer { invocation ->
            val exec = invocation.arguments[0] as ProcessExecution
            exec.copy(id = UUID.randomUUID())
        }
        whenever(snapshotRepository.existsByTickerAndDate(ticker, today)).thenReturn(true)

        val result = service.execute("test-correlation-id")

        assertEquals(1, result.processedStocks)
        assertEquals(1, result.skippedStocks)
        verify(snapshotRepository, never()).save(any())
    }

    @Test
    fun `should skip entire process when already completed today`() {
        val existing =
            ProcessExecution(
                id = UUID.randomUUID(),
                executionDate = LocalDate.now(),
                status = ProcessStatus.COMPLETED,
                totalStocks = 8,
                processedStocks = 8,
                failedStocks = 0,
                startedAt = java.time.Instant.now(),
                correlationId = "existing",
            )
        whenever(processExecutionRepository.findByExecutionDate(LocalDate.now())).thenReturn(existing)

        val result = service.execute("test-correlation-id")

        assertEquals(existing.id, result.processExecutionId)
        verify(monitoredStocksPort, never()).getMonitoredTickers()
    }
}
