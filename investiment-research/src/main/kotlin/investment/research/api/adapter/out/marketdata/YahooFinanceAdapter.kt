package investment.research.api.adapter.out.marketdata

import investment.research.api.application.port.out.MarketDataProviderPort
import investment.research.api.domain.exception.MarketDataUnavailableException
import investment.research.api.domain.model.MarketDataQuote
import investment.research.api.domain.valueobject.Price
import investment.research.api.domain.valueobject.Provider
import investment.research.api.domain.valueobject.SnapshotDate
import investment.research.api.domain.valueobject.Ticker
import investment.research.api.domain.valueobject.Volume
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker
import io.github.resilience4j.retry.annotation.Retry
import io.github.resilience4j.timelimiter.annotation.TimeLimiter
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.stereotype.Component
import java.util.concurrent.CompletableFuture

@Component
@ConditionalOnProperty(name = ["providers.yahoo-finance.enabled"], havingValue = "true", matchIfMissing = true)
class YahooFinanceAdapter(
    private val client: YahooFinanceClient,
) : MarketDataProviderPort {

    override fun provider(): Provider = Provider.YAHOO_FINANCE

    @Retry(name = "yahooFinance")
    @CircuitBreaker(name = "yahooFinance")
    @TimeLimiter(name = "yahooFinance")
    fun fetchQuoteAsync(ticker: Ticker, date: SnapshotDate): CompletableFuture<MarketDataQuote> =
        CompletableFuture.supplyAsync { fetchQuoteInternal(ticker, date) }

    override fun fetchQuote(ticker: Ticker, date: SnapshotDate): MarketDataQuote =
        fetchQuoteInternal(ticker, date)

    private fun fetchQuoteInternal(ticker: Ticker, date: SnapshotDate): MarketDataQuote {
        val symbol = "${ticker.value}.SA"
        val response = client.getChart(symbol)

        if (response.chart?.error != null) {
            throw MarketDataUnavailableException(
                ticker.value,
                RuntimeException(response.chart.error.description ?: "Yahoo Finance error"),
            )
        }

        val result = response.chart?.result?.firstOrNull()
            ?: throw MarketDataUnavailableException(ticker.value, RuntimeException("Empty Yahoo Finance response"))

        val meta = result.meta
        val quote = result.indicators?.quote?.firstOrNull()

        val open = meta?.regularMarketOpen ?: quote?.open?.lastOrNull()
            ?: throw MarketDataUnavailableException(ticker.value, RuntimeException("Missing open price"))
        val close = meta?.regularMarketPrice ?: quote?.close?.lastOrNull()
            ?: throw MarketDataUnavailableException(ticker.value, RuntimeException("Missing close price"))
        val high = meta?.regularMarketDayHigh ?: quote?.high?.lastOrNull() ?: close
        val low = meta?.regularMarketDayLow ?: quote?.low?.lastOrNull() ?: close
        val volume = meta?.regularMarketVolume ?: quote?.volume?.lastOrNull() ?: 0L

        return MarketDataQuote(
            ticker = ticker,
            snapshotDate = date,
            openPrice = Price.of(open),
            closePrice = Price.of(close),
            highPrice = Price.of(high),
            lowPrice = Price.of(low),
            volume = Volume.of(volume),
            provider = Provider.YAHOO_FINANCE,
        )
    }
}
