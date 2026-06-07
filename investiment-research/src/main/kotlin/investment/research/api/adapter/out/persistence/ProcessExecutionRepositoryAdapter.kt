package investment.research.api.adapter.out.persistence

import investment.research.api.adapter.out.persistence.mapper.PersistenceMapper
import investment.research.api.adapter.out.persistence.repository.JpaProcessExecutionRepository
import investment.research.api.application.port.out.ProcessExecutionRepositoryPort
import investment.research.api.domain.model.ProcessExecution
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Component
import java.time.LocalDate

@Component
class ProcessExecutionRepositoryAdapter(
    private val repository: JpaProcessExecutionRepository,
    private val mapper: PersistenceMapper,
) : ProcessExecutionRepositoryPort {

    override fun save(execution: ProcessExecution): ProcessExecution {
        val entity = mapper.toEntity(execution)
        return mapper.toDomain(repository.save(entity))
    }

    override fun findByExecutionDate(date: LocalDate): ProcessExecution? =
        repository.findByExecutionDate(date).map { mapper.toDomain(it) }.orElse(null)

    override fun findAllOrderByStartedAtDesc(limit: Int): List<ProcessExecution> =
        repository.findAllByOrderByStartedAtDesc(PageRequest.of(0, limit)).map { mapper.toDomain(it) }

    override fun findCompletedByDate(date: LocalDate): ProcessExecution? =
        repository.findCompletedByDate(date).map { mapper.toDomain(it) }.orElse(null)
}
