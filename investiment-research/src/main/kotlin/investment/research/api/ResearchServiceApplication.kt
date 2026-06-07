package investment.research.api

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.cloud.openfeign.EnableFeignClients
import org.springframework.scheduling.annotation.EnableScheduling

@SpringBootApplication
@EnableFeignClients
@EnableScheduling
class ResearchServiceApplication

fun main(args: Array<String>) {
    runApplication<ResearchServiceApplication>(*args)
}
