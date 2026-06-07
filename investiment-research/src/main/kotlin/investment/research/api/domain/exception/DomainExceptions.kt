package investment.research.api.domain.exception

open class DomainException(message: String, cause: Throwable? = null) : RuntimeException(message, cause)

class InvalidTickerException(ticker: String) : DomainException("Invalid ticker: $ticker")

class InvalidPriceException(message: String) : DomainException(message)

class InvalidVolumeException(volume: Long) : DomainException("Invalid volume: $volume")

class StockNotFoundException(ticker: String) : DomainException("Stock not found: $ticker")

class SnapshotNotFoundException(ticker: String, date: String? = null) :
    DomainException(
        if (date != null) "Snapshot not found for $ticker on $date"
        else "No snapshot found for $ticker",
    )

class FeatureNotFoundException(ticker: String) : DomainException("Features not found for $ticker")

class MarketDataUnavailableException(ticker: String, cause: Throwable? = null) :
    DomainException("Market data unavailable for $ticker", cause)

class DuplicateSnapshotException(ticker: String, date: String) :
    DomainException("Snapshot already exists for $ticker on $date")

class InsufficientHistoricalDataException(ticker: String, requiredDays: Int) :
    DomainException("Insufficient historical data for $ticker. Required: $requiredDays days")
