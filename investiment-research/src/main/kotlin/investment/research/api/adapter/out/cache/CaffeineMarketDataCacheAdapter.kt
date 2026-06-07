package investment.research.api.adapter.out.cache

import com.github.benmanes.caffeine.cache.Caffeine
import investment.research.api.application.port.out.MarketDataCachePort
import investment.research.api.domain.model.MarketDataQuote
import investment.research.api.domain.valueobject.SnapshotDate
import investment.research.api.domain.valueobject.Ticker
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import java.util.concurrent.TimeUnit

@Component
class CaffeineMarketDataCacheAdapter(
    @Value("\${cache.market-data.ttl-minutes:60}") ttlMinutes: Long,
    @Value("\${cache.market-data.max-size:500}") maxSize: Long,
) : MarketDataCachePort {

    private val cache =
        Caffeine.newBuilder()
            .expireAfterWrite(ttlMinutes, TimeUnit.MINUTES)
            .maximumSize(maxSize)
            .recordStats()
            .build<String, MarketDataQuote>()

    override fun get(ticker: Ticker, date: SnapshotDate): MarketDataQuote? =
        cache.getIfPresent(cacheKey(ticker, date))

    override fun put(quote: MarketDataQuote) {
        cache.put(cacheKey(quote.ticker, quote.snapshotDate), quote)
    }

    override fun invalidate(ticker: Ticker, date: SnapshotDate) {
        cache.invalidate(cacheKey(ticker, date))
    }

    private fun cacheKey(ticker: Ticker, date: SnapshotDate): String = "${ticker.value}:${date}"

    fun stats() = cache.stats()
}
