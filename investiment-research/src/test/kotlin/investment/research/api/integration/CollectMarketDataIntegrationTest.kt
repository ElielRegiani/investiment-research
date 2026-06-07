package investment.research.api.integration

import investment.research.api.application.port.`in`.CollectMarketDataUseCase
import investment.research.api.application.port.`in`.GetStockFeaturesUseCase
import investment.research.api.application.port.`in`.GetStockSnapshotUseCase
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.testcontainers.containers.PostgreSQLContainer
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers

@SpringBootTest
@ActiveProfiles("test")
@Testcontainers
class CollectMarketDataIntegrationTest {

    companion object {
        @Container
        @JvmStatic
        val postgres =
            PostgreSQLContainer("postgres:17-alpine")
                .withDatabaseName("research_db")
                .withUsername("research")
                .withPassword("research")

        @JvmStatic
        @DynamicPropertySource
        fun configureProperties(registry: DynamicPropertyRegistry) {
            registry.add("spring.datasource.url", postgres::getJdbcUrl)
            registry.add("spring.datasource.username", postgres::getUsername)
            registry.add("spring.datasource.password", postgres::getPassword)
        }
    }

    @Autowired
    private lateinit var collectMarketDataUseCase: CollectMarketDataUseCase

    @Autowired
    private lateinit var getStockSnapshotUseCase: GetStockSnapshotUseCase

    @Autowired
    private lateinit var getStockFeaturesUseCase: GetStockFeaturesUseCase

    @Test
    fun `should collect and persist market data end to end`() {
        val result = collectMarketDataUseCase.execute("integration-test")

        assertEquals(2, result.totalStocks)
        assertEquals(2, result.processedStocks)
        assertEquals(0, result.failedStocks)

        val snapshot = getStockSnapshotUseCase.getLatest("PETR4")
        assertNotNull(snapshot.closePrice)

        val features = getStockFeaturesUseCase.getLatestFeatures("PETR4")
        assertNotNull(features)
    }

    @Test
    fun `should be idempotent on second execution same day`() {
        collectMarketDataUseCase.execute("first-run")
        val secondResult = collectMarketDataUseCase.execute("second-run")

        assertEquals("COMPLETED", secondResult.status)
        assertEquals(2, secondResult.skippedStocks)
    }
}
