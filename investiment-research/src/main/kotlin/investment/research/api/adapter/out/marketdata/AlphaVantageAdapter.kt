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
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.stereotype.Component
import java.util.concurrent.CompletableFuture

@Component
@ConditionalOnProperty(name = ["providers.alpha-vantage.enabled"], havingValue = "true", matchIfMissing = true)
class AlphaVantageAdapter(
    private val client: AlphaVantageClient,
    @Value("\${providers.alpha-vantage.api-key}") private val apiKey: String,
) : MarketDataProviderPort {

    override fun provider(): Provider = Provider.ALPHA_VANTAGE

    @Retry(name = "alphaVantage")
    @CircuitBreaker(name = "alphaVantage")
    @TimeLimiter(name = "alphaVantage")
    fun fetchQuoteAsync(ticker: Ticker, date: SnapshotDate): CompletableFuture<MarketDataQuote> =
        CompletableFuture.supplyAsync { fetchQuoteInternal(ticker, date) }

    override fun fetchQuote(ticker: Ticker, date: SnapshotDate): MarketDataQuote =
        fetchQuoteInternal(ticker, date)

    private fun fetchQuoteInternal(ticker: Ticker, date: SnapshotDate): MarketDataQuote {
        val response = client.getDailyQuote(symbol = "${ticker.value}.SAO", apikey = apiKey)

        if (response.ErrorMessage != null || response.Note != null) {
            throw MarketDataUnavailableException(
                ticker.value,
                RuntimeException(response.ErrorMessage ?: response.Note),
            )
        }

        val timeSeries = response.TimeSeriesDaily
            ?: throw MarketDataUnavailableException(ticker.value, RuntimeException("Empty Alpha Vantage response"))

        val dateKey = date.toLocalDate().toString()
        val dailyData = timeSeries[dateKey]
            ?: timeSeries.entries.firstOrNull()?.value
            ?: throw MarketDataUnavailableException(ticker.value, RuntimeException("No data for date $dateKey"))

        return MarketDataQuote(
            ticker = ticker,
            snapshotDate = date,
            openPrice = Price.of(dailyData.open ?: "0"),
            closePrice = Price.of(dailyData.close ?: "0"),
            highPrice = Price.of(dailyData.high ?: "0"),
            lowPrice = Price.of(dailyData.low ?: "0"),
            volume = Volume.of(dailyData.volume?.toLongOrNull() ?: 0L),
            provider = Provider.ALPHA_VANTAGE,
        )
    }
}
