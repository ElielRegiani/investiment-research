package investment.research.api.adapter.out.marketdata

import investment.research.api.application.port.out.MarketDataProviderPort
import investment.research.api.domain.model.MarketDataQuote
import investment.research.api.domain.valueobject.Price
import investment.research.api.domain.valueobject.Provider
import investment.research.api.domain.valueobject.SnapshotDate
import investment.research.api.domain.valueobject.Ticker
import investment.research.api.domain.valueobject.Volume
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.stereotype.Component
import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.random.Random

@Component
@ConditionalOnProperty(name = ["providers.mock.enabled"], havingValue = "true", matchIfMissing = true)
class MockProviderAdapter : MarketDataProviderPort {

    override fun provider(): Provider = Provider.MOCK

    override fun fetchQuote(ticker: Ticker, date: SnapshotDate): MarketDataQuote {
        val seed = ticker.value.hashCode() + date.toLocalDate().toEpochDay().toInt()
        val random = Random(seed)

        val basePrice = BASE_PRICES[ticker.value] ?: 30.0
        val variation = random.nextDouble(-0.03, 0.03)
        val close = basePrice * (1 + variation)
        val open = close * (1 + random.nextDouble(-0.01, 0.01))
        val high = maxOf(open, close) * (1 + random.nextDouble(0.0, 0.02))
        val low = minOf(open, close) * (1 - random.nextDouble(0.0, 0.02))
        val volume = random.nextLong(1_000_000, 50_000_000)

        return MarketDataQuote(
            ticker = ticker,
            snapshotDate = date,
            openPrice = Price.of(BigDecimal(open).setScale(4, RoundingMode.HALF_UP)),
            closePrice = Price.of(BigDecimal(close).setScale(4, RoundingMode.HALF_UP)),
            highPrice = Price.of(BigDecimal(high).setScale(4, RoundingMode.HALF_UP)),
            lowPrice = Price.of(BigDecimal(low).setScale(4, RoundingMode.HALF_UP)),
            volume = Volume.of(volume),
            provider = Provider.MOCK,
        )
    }

    companion object {
        private val BASE_PRICES =
            mapOf(
                "PETR4" to 38.50,
                "VALE3" to 62.30,
                "BBAS3" to 28.10,
                "ITUB4" to 32.70,
                "BBDC4" to 14.20,
                "WEGE3" to 42.80,
                "ABEV3" to 12.45,
                "EGIE3" to 41.60,
            )
    }
}
