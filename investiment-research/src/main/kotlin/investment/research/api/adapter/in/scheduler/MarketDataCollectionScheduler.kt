package investment.research.api.adapter.`in`.scheduler

import investment.research.api.application.port.`in`.CollectMarketDataUseCase
import investment.research.api.shared.logging.StructuredLogger
import org.slf4j.MDC
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import java.util.UUID

@Component
class MarketDataCollectionScheduler(
    private val collectMarketDataUseCase: CollectMarketDataUseCase,
    private val structuredLogger: StructuredLogger,
) {
    @Scheduled(cron = "\${market.cron}", zone = "America/Sao_Paulo")
    fun collectMarketData() {
        val correlationId = UUID.randomUUID().toString()
        MDC.put("correlationId", correlationId)
        try {
            structuredLogger.info(
                "Scheduler triggered market data collection",
                mapOf("correlationId" to correlationId),
            )
            collectMarketDataUseCase.execute(correlationId)
        } catch (ex: Exception) {
            structuredLogger.error(
                "Scheduler collection failed",
                mapOf("correlationId" to correlationId, "error" to ex.message.orEmpty()),
                ex,
            )
        } finally {
            MDC.remove("correlationId")
        }
    }
}
