package investment.research.api.application.port.`in`

import investment.research.api.domain.model.StockFeature
import investment.research.api.domain.model.StockSnapshot
import investment.research.api.domain.model.ProcessExecution
import investment.research.api.domain.valueobject.SnapshotDate
import investment.research.api.domain.valueobject.Ticker

interface GetStockSnapshotUseCase {
    fun getLatest(ticker: String): StockSnapshot
}

interface GetStockHistoryUseCase {
    fun getHistory(ticker: String, from: String, to: String): List<StockSnapshot>
}

interface GetStockFeaturesUseCase {
    fun getLatestFeatures(ticker: String): StockFeature
}

interface GetProcessExecutionsUseCase {
    fun getExecutions(limit: Int = 50): List<ProcessExecution>
}
