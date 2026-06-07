package investment.research.api.domain.service

import investment.research.api.domain.model.StockFeature
import investment.research.api.domain.model.StockSnapshot
import investment.research.api.domain.valueobject.SnapshotDate
import investment.research.api.domain.valueobject.Ticker
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

class TechnicalIndicatorCalculator {

    fun calculate(
        ticker: Ticker,
        snapshotDate: SnapshotDate,
        historicalSnapshots: List<StockSnapshot>,
        currentSnapshot: StockSnapshot,
    ): StockFeature {
        val sorted = historicalSnapshots.sortedBy { it.snapshotDate.toLocalDate() }
        val closePrices = sorted.map { it.closePrice.toScaled() }
        val volumes = sorted.map { it.volume.value.toBigDecimal() }

        return StockFeature(
            ticker = ticker,
            snapshotDate = snapshotDate,
            sma7 = calculateSma(closePrices, SMA_SHORT),
            sma30 = calculateSma(closePrices, SMA_LONG),
            ema7 = calculateEma(closePrices, EMA_SHORT),
            ema30 = calculateEma(closePrices, EMA_LONG),
            return7Days = calculateReturn(closePrices, RETURN_SHORT),
            return30Days = calculateReturn(closePrices, RETURN_LONG),
            volatility = calculateVolatility(closePrices),
            dailyAmplitude = currentSnapshot.dailyAmplitudePercentage(),
            averageVolume = calculateSma(volumes, SMA_SHORT),
        )
    }

    private fun calculateSma(values: List<BigDecimal>, period: Int): BigDecimal? {
        if (values.size < period) return null
        val window = values.takeLast(period)
        val sum = window.fold(BigDecimal.ZERO) { acc, v -> acc.add(v) }
        return sum.divide(BigDecimal(period), SCALE, RoundingMode.HALF_UP)
    }

    private fun calculateEma(values: List<BigDecimal>, period: Int): BigDecimal? {
        if (values.size < period) return null
        val multiplier = BigDecimal(2).divide(BigDecimal(period + 1), SCALE, RoundingMode.HALF_UP)
        var ema = values.take(period).fold(BigDecimal.ZERO) { acc, v -> acc.add(v) }
            .divide(BigDecimal(period), SCALE, RoundingMode.HALF_UP)

        values.drop(period).forEach { price ->
            ema = price.subtract(ema).multiply(multiplier).add(ema)
        }
        return ema.setScale(SCALE, RoundingMode.HALF_UP)
    }

    private fun calculateReturn(closePrices: List<BigDecimal>, period: Int): BigDecimal? {
        if (closePrices.size <= period) return null
        val current = closePrices.last()
        val past = closePrices[closePrices.size - period - 1]
        if (past == BigDecimal.ZERO) return BigDecimal.ZERO
        return current.subtract(past)
            .divide(past, SCALE, RoundingMode.HALF_UP)
            .multiply(BigDecimal(100))
    }

    private fun calculateVolatility(closePrices: List<BigDecimal>): BigDecimal? {
        if (closePrices.size < 2) return null
        val returns = closePrices.zipWithNext { prev, curr ->
            if (prev == BigDecimal.ZERO) BigDecimal.ZERO
            else curr.subtract(prev).divide(prev, SCALE, RoundingMode.HALF_UP)
        }
        val mean = returns.fold(BigDecimal.ZERO) { acc, r -> acc.add(r) }
            .divide(BigDecimal(returns.size), SCALE, RoundingMode.HALF_UP)
        val variance = returns.fold(BigDecimal.ZERO) { acc, r ->
            acc.add(r.subtract(mean).pow(2, MathContext(SCALE, RoundingMode.HALF_UP)))
        }.divide(BigDecimal(returns.size), SCALE, RoundingMode.HALF_UP)
        return BigDecimal(Math.sqrt(variance.toDouble())).setScale(SCALE, RoundingMode.HALF_UP)
    }

    companion object {
        const val SMA_SHORT = 7
        const val SMA_LONG = 30
        const val EMA_SHORT = 7
        const val EMA_LONG = 30
        const val RETURN_SHORT = 7
        const val RETURN_LONG = 30
        private const val SCALE = 6
    }
}
