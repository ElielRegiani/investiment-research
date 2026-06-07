package investment.research.api.application.port.out

import investment.research.api.domain.model.ProcessExecution
import java.time.LocalDate

interface ProcessExecutionRepositoryPort {
    fun save(execution: ProcessExecution): ProcessExecution

    fun findByExecutionDate(date: LocalDate): ProcessExecution?

    fun findAllOrderByStartedAtDesc(limit: Int): List<ProcessExecution>

    fun findCompletedByDate(date: LocalDate): ProcessExecution?
}
