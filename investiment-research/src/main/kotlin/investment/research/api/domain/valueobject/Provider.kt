package investment.research.api.domain.valueobject

enum class Provider(val displayName: String) {
    YAHOO_FINANCE("Yahoo Finance"),
    ALPHA_VANTAGE("Alpha Vantage"),
    MOCK("Mock Provider"),
    ;

    companion object {
        fun fromString(value: String): Provider =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) || it.displayName.equals(value, ignoreCase = true) }
                ?: throw IllegalArgumentException("Unknown provider: $value")
    }
}
