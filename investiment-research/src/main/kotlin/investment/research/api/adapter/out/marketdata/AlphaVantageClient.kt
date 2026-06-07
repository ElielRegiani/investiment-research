package investment.research.api.adapter.out.marketdata

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestParam

@FeignClient(
    name = "alphaVantageClient",
    url = "\${providers.alpha-vantage.base-url}",
    configuration = [AlphaVantageFeignConfig::class],
)
interface AlphaVantageClient {
    @GetMapping("/query")
    fun getDailyQuote(
        @RequestParam function: String = "TIME_SERIES_DAILY",
        @RequestParam symbol: String,
        @RequestParam apikey: String,
    ): AlphaVantageResponse
}

@JsonIgnoreProperties(ignoreUnknown = true)
data class AlphaVantageResponse(
    val MetaData: Map<String, String>? = null,
    val TimeSeriesDaily: Map<String, AlphaVantageDailyData>? = null,
    val Note: String? = null,
    val Information: String? = null,
    val ErrorMessage: String? = null,
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class AlphaVantageDailyData(
    val open: String? = null,
    val high: String? = null,
    val low: String? = null,
    val close: String? = null,
    val volume: String? = null,
)
