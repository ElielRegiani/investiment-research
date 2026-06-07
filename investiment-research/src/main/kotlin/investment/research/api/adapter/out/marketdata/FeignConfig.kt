package investment.research.api.adapter.out.marketdata

import feign.Request
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.util.concurrent.TimeUnit

@Configuration
class YahooFinanceFeignConfig {
    @Bean
    fun yahooFinanceRequestOptions(): Request.Options =
        Request.Options(5, TimeUnit.SECONDS, 5, TimeUnit.SECONDS, true)
}

@Configuration
class AlphaVantageFeignConfig {
    @Bean
    fun alphaVantageRequestOptions(): Request.Options =
        Request.Options(8, TimeUnit.SECONDS, 8, TimeUnit.SECONDS, true)
}
