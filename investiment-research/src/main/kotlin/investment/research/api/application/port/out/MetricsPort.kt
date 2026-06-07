package investment.research.api.application.port.out

import investment.research.api.domain.valueobject.Provider
import investment.research.api.domain.valueobject.Ticker

interface MetricsPort {
    fun recordCollectionDuration(durationMs: Long)

    fun recordProviderSuccess(provider: Provider)

    fun recordProviderFailure(provider: Provider)

    fun recordRecordsSaved(count: Int)

    fun recordProcessingError(ticker: Ticker)

    fun recordStockProcessingDuration(ticker: Ticker, durationMs: Long)

    fun recordProviderResponseTime(provider: Provider, durationMs: Long)
}
