package investment.research.api.adapter.`in`.rest

import investment.research.api.application.port.`in`.GetProcessExecutionsUseCase
import investment.research.api.application.port.`in`.GetStockFeaturesUseCase
import investment.research.api.application.port.`in`.GetStockHistoryUseCase
import investment.research.api.application.port.`in`.GetStockSnapshotUseCase
import investment.research.api.domain.exception.SnapshotNotFoundException
import investment.research.api.domain.model.StockSnapshot
import investment.research.api.domain.valueobject.Price
import investment.research.api.domain.valueobject.Provider
import investment.research.api.domain.valueobject.SnapshotDate
import investment.research.api.domain.valueobject.Ticker
import investment.research.api.domain.valueobject.Volume
import org.junit.jupiter.api.Test
import org.mockito.kotlin.whenever
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@WebMvcTest(StockController::class, ProcessController::class, GlobalExceptionHandler::class)
class StockControllerTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @MockBean
    private lateinit var getStockSnapshotUseCase: GetStockSnapshotUseCase

    @MockBean
    private lateinit var getStockHistoryUseCase: GetStockHistoryUseCase

    @MockBean
    private lateinit var getStockFeaturesUseCase: GetStockFeaturesUseCase

    @MockBean
    private lateinit var getProcessExecutionsUseCase: GetProcessExecutionsUseCase

    @Test
    fun `should return latest snapshot`() {
        val snapshot =
            StockSnapshot.create(
                ticker = Ticker.ofUnsafe("PETR4"),
                snapshotDate = SnapshotDate.today(),
                openPrice = Price.of(38.0),
                closePrice = Price.of(39.0),
                highPrice = Price.of(40.0),
                lowPrice = Price.of(37.0),
                volume = Volume.of(1_000_000),
                provider = Provider.MOCK,
            )
        whenever(getStockSnapshotUseCase.getLatest("PETR4")).thenReturn(snapshot)

        mockMvc.get("/api/v1/stocks/PETR4") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            jsonPath("$.ticker") { value("PETR4") }
            jsonPath("$.closePrice") { value(39.0) }
        }
    }

    @Test
    fun `should return 404 when snapshot not found`() {
        whenever(getStockSnapshotUseCase.getLatest("XXXX9")).thenThrow(SnapshotNotFoundException("XXXX9"))

        mockMvc.get("/api/v1/stocks/XXXX9") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isNotFound() }
            jsonPath("$.message") { exists() }
        }
    }

    @Test
    fun `should reject invalid ticker format`() {
        mockMvc.get("/api/v1/stocks/invalid!!") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isBadRequest() }
        }
    }
}
