package investment.research.api.domain.valueobject

import investment.research.api.domain.exception.InvalidPriceException
import java.math.BigDecimal
import java.math.RoundingMode

@JvmInline
value class Price private constructor(val value: BigDecimal) {
    init {
        require(value >= BigDecimal.ZERO) { "Price cannot be negative: $value" }
    }

    fun add(other: Price): Price = of(value.add(other.value))

    fun subtract(other: Price): Price {
        val result = value.subtract(other.value)
        if (result < BigDecimal.ZERO) throw InvalidPriceException("Subtraction result cannot be negative")
        return of(result)
    }

    fun percentageChange(from: Price): BigDecimal {
        if (from.value == BigDecimal.ZERO) return BigDecimal.ZERO
        return value
            .subtract(from.value)
            .divide(from.value, 6, RoundingMode.HALF_UP)
            .multiply(BigDecimal(100))
    }

    fun toScaled(scale: Int = 4): BigDecimal = value.setScale(scale, RoundingMode.HALF_UP)

    override fun toString(): String = value.toPlainString()

    companion object {
        fun of(value: BigDecimal): Price {
            if (value < BigDecimal.ZERO) throw InvalidPriceException("Price cannot be negative: $value")
            return Price(value.setScale(4, RoundingMode.HALF_UP))
        }

        fun of(value: Double): Price = of(BigDecimal.valueOf(value))

        fun of(value: String): Price = of(BigDecimal(value))
    }
}
