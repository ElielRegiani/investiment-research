package investment.research.api.application.port.out

import investment.research.api.domain.valueobject.Ticker

interface MonitoredStocksPort {
    fun getMonitoredTickers(): List<Ticker>
}
