package investment.research.api.adapter.`in`.rest

import investment.research.api.adapter.`in`.rest.dto.ProcessExecutionResponse
import investment.research.api.adapter.`in`.rest.dto.StockFeatureResponse
import investment.research.api.adapter.`in`.rest.dto.StockSnapshotResponse
import investment.research.api.application.port.`in`.GetProcessExecutionsUseCase
import investment.research.api.application.port.`in`.GetStockFeaturesUseCase
import investment.research.api.application.port.`in`.GetStockHistoryUseCase
import investment.research.api.application.port.`in`.GetStockSnapshotUseCase
import jakarta.validation.constraints.Pattern
import org.springframework.http.ResponseEntity
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1")
@Validated
class StockController(
    private val getStockSnapshotUseCase: GetStockSnapshotUseCase,
    private val getStockHistoryUseCase: GetStockHistoryUseCase,
    private val getStockFeaturesUseCase: GetStockFeaturesUseCase,
) {
    @GetMapping("/stocks/{ticker}")
    fun getLatestSnapshot(
        @PathVariable
        @Pattern(regexp = "^[A-Za-z0-9.]{1,10}$", message = "Invalid ticker format")
        ticker: String,
    ): ResponseEntity<StockSnapshotResponse> {
        val snapshot = getStockSnapshotUseCase.getLatest(ticker)
        return ResponseEntity.ok(StockSnapshotResponse.from(snapshot))
    }

    @GetMapping("/stocks/{ticker}/history")
    fun getHistory(
        @PathVariable
        @Pattern(regexp = "^[A-Za-z0-9.]{1,10}$", message = "Invalid ticker format")
        ticker: String,
        @RequestParam from: String,
        @RequestParam to: String,
    ): ResponseEntity<List<StockSnapshotResponse>> {
        val history = getStockHistoryUseCase.getHistory(ticker, from, to)
        return ResponseEntity.ok(history.map { StockSnapshotResponse.from(it) })
    }

    @GetMapping("/stocks/{ticker}/features")
    fun getFeatures(
        @PathVariable
        @Pattern(regexp = "^[A-Za-z0-9.]{1,10}$", message = "Invalid ticker format")
        ticker: String,
    ): ResponseEntity<StockFeatureResponse> {
        val features = getStockFeaturesUseCase.getLatestFeatures(ticker)
        return ResponseEntity.ok(StockFeatureResponse.from(features))
    }
}

@RestController
@RequestMapping("/api/v1/processes")
class ProcessController(
    private val getProcessExecutionsUseCase: GetProcessExecutionsUseCase,
) {
    @GetMapping
    fun getProcesses(
        @RequestParam(defaultValue = "50") limit: Int,
    ): ResponseEntity<List<ProcessExecutionResponse>> {
        val executions = getProcessExecutionsUseCase.getExecutions(limit)
        return ResponseEntity.ok(executions.map { ProcessExecutionResponse.from(it) })
    }
}
