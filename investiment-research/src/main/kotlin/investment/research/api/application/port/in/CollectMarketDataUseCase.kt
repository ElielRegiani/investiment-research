package investment.research.api.application.port.in

interface CollectMarketDataUseCase {
    fun execute(correlationId: String? = null): CollectMarketDataResult
}

data class CollectMarketDataResult(
    val processExecutionId: java.util.UUID,
    val totalStocks: Int,
    val processedStocks: Int,
    val failedStocks: Int,
    val skippedStocks: Int,
    val status: String,
)
