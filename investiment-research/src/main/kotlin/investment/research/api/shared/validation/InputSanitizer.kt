package investment.research.api.shared.validation

import org.springframework.stereotype.Component

@Component
class InputSanitizer {
    private val tickerPattern = Regex("^[A-Za-z0-9.]{1,10}$")
    private val datePattern = Regex("^\\d{4}-\\d{2}-\\d{2}$")

    fun sanitizeTicker(raw: String): String {
        val cleaned = raw.trim().uppercase().replace(Regex("[^A-Z0-9.]"), "")
        require(cleaned.isNotBlank()) { "Ticker cannot be empty" }
        require(tickerPattern.matches(cleaned)) { "Invalid ticker format" }
        return cleaned
    }

    fun sanitizeDate(raw: String): String {
        val cleaned = raw.trim()
        require(datePattern.matches(cleaned)) { "Invalid date format. Expected yyyy-MM-dd" }
        return cleaned
    }
}
