package investment.research.api.domain.valueobject

import java.time.LocalDate
import java.time.format.DateTimeFormatter

@JvmInline
value class SnapshotDate private constructor(val value: LocalDate) {
    fun isToday(reference: LocalDate = LocalDate.now()): Boolean = value == reference

    fun isBefore(other: SnapshotDate): Boolean = value.isBefore(other.value)

    fun isAfter(other: SnapshotDate): Boolean = value.isAfter(other.value)

    fun toLocalDate(): LocalDate = value

    override fun toString(): String = value.format(FORMATTER)

    companion object {
        private val FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE

        fun of(date: LocalDate): SnapshotDate = SnapshotDate(date)

        fun today(): SnapshotDate = of(LocalDate.now())

        fun parse(value: String): SnapshotDate = of(LocalDate.parse(value, FORMATTER))
    }
}
