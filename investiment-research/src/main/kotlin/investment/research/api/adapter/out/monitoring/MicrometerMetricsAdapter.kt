package investment.research.api.adapter.out.monitoring

import investment.research.api.application.port.out.MetricsPort
import investment.research.api.domain.valueobject.Provider
import investment.research.api.domain.valueobject.Ticker
import io.micrometer.core.instrument.MeterRegistry
import io.micrometer.core.instrument.Timer
import org.springframework.stereotype.Component
import java.util.concurrent.TimeUnit

@Component
class MicrometerMetricsAdapter(
    private val meterRegistry: MeterRegistry,
) : MetricsPort {

    override fun recordCollectionDuration(durationMs: Long) {
        meterRegistry.timer("market_data_collection_duration").record(durationMs, TimeUnit.MILLISECONDS)
    }

    override fun recordProviderSuccess(provider: Provider) {
        meterRegistry.counter("market_data_provider_success", "provider", provider.name).increment()
    }

    override fun recordProviderFailure(provider: Provider) {
        meterRegistry.counter("market_data_provider_failure", "provider", provider.name).increment()
    }

    override fun recordRecordsSaved(count: Int) {
        meterRegistry.counter("market_data_records_saved").increment(count.toDouble())
    }

    override fun recordProcessingError(ticker: Ticker) {
        meterRegistry.counter("market_data_processing_errors", "ticker", ticker.value).increment()
    }

    override fun recordStockProcessingDuration(ticker: Ticker, durationMs: Long) {
        getStockTimer(ticker).record(durationMs, TimeUnit.MILLISECONDS)
    }

    override fun recordProviderResponseTime(provider: Provider, durationMs: Long) {
        getProviderTimer(provider).record(durationMs, TimeUnit.MILLISECONDS)
    }

    private fun getStockTimer(ticker: Ticker): Timer =
        Timer.builder("stock_processing_duration")
            .tag("ticker", ticker.value)
            .register(meterRegistry)

    private fun getProviderTimer(provider: Provider): Timer =
        Timer.builder("provider_response_time")
            .tag("provider", provider.name)
            .register(meterRegistry)
}
