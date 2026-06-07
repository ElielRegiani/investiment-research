package investment.research.api.adapter.out.marketdata

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestParam

@FeignClient(
    name = "yahooFinanceClient",
    url = "\${providers.yahoo-finance.base-url}",
    configuration = [YahooFinanceFeignConfig::class],
)
interface YahooFinanceClient {
    @GetMapping("/v8/finance/chart/{symbol}")
    fun getChart(
        @PathVariable symbol: String,
        @RequestParam interval: String = "1d",
        @RequestParam range: String = "1d",
    ): YahooChartResponse
}

@JsonIgnoreProperties(ignoreUnknown = true)
data class YahooChartResponse(
    val chart: YahooChart? = null,
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class YahooChart(
    val result: List<YahooChartResult>? = null,
    val error: YahooError? = null,
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class YahooChartResult(
    val meta: YahooMeta? = null,
    val timestamp: List<Long>? = null,
    val indicators: YahooIndicators? = null,
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class YahooMeta(
    val regularMarketPrice: Double? = null,
    val regularMarketOpen: Double? = null,
    val regularMarketDayHigh: Double? = null,
    val regularMarketDayLow: Double? = null,
    val regularMarketVolume: Long? = null,
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class YahooIndicators(
    val quote: List<YahooQuote>? = null,
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class YahooQuote(
    val open: List<Double?>? = null,
    val close: List<Double?>? = null,
    val high: List<Double?>? = null,
    val low: List<Double?>? = null,
    val volume: List<Long?>? = null,
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class YahooError(
    val code: String? = null,
    val description: String? = null,
)
