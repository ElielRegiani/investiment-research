package investment.research.api.domain.valueobject

import investment.research.api.domain.exception.InvalidTickerException

@JvmInline
value class Ticker private constructor(val value: String) {
    init {
        require(value.isNotBlank()) { "Ticker cannot be blank" }
        require(TICKER_PATTERN.matches(value)) {
            "Invalid ticker format: $value. Expected format: 4 letters + 1-2 digits (e.g. PETR4)"
        }
    }

    override fun toString(): String = value

    companion object {
        private val TICKER_PATTERN = Regex("^[A-Z]{4}\\d{1,2}$")

        fun of(raw: String): Ticker {
            val normalized = raw.trim().uppercase()
            if (!TICKER_PATTERN.matches(normalized)) {
                throw InvalidTickerException(raw)
            }
            return Ticker(normalized)
        }

        fun ofUnsafe(raw: String): Ticker = Ticker(raw.trim().uppercase())
    }
}
