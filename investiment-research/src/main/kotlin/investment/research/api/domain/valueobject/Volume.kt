package investment.research.api.domain.valueobject

import investment.research.api.domain.exception.InvalidVolumeException

@JvmInline
value class Volume private constructor(val value: Long) {
    init {
        require(value >= 0) { "Volume cannot be negative: $value" }
    }

    override fun toString(): String = value.toString()

    companion object {
        fun of(value: Long): Volume {
            if (value < 0) throw InvalidVolumeException(value)
            return Volume(value)
        }
    }
}
