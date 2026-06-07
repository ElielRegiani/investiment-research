package investment.research.api.adapter.out.persistence

import investment.research.api.adapter.out.persistence.mapper.PersistenceMapper
import investment.research.api.adapter.out.persistence.repository.JpaProviderExecutionRepository
import investment.research.api.application.port.out.ProviderExecutionRepositoryPort
import investment.research.api.domain.model.ProviderExecution
import org.springframework.stereotype.Component
import java.util.UUID

@Component
class ProviderExecutionRepositoryAdapter(
    private val repository: JpaProviderExecutionRepository,
    private val mapper: PersistenceMapper,
) : ProviderExecutionRepositoryPort {

    override fun save(execution: ProviderExecution): ProviderExecution {
        val entity = mapper.toEntity(execution)
        return mapper.toDomain(repository.save(entity))
    }

    override fun findByProcessExecutionId(processExecutionId: UUID): List<ProviderExecution> =
        repository.findByProcessExecutionId(processExecutionId).map { mapper.toDomain(it) }
}
