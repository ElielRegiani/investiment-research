package investment.research.api.application.port.out

import investment.research.api.domain.model.ProviderExecution

interface ProviderExecutionRepositoryPort {
    fun save(execution: ProviderExecution): ProviderExecution

    fun findByProcessExecutionId(processExecutionId: java.util.UUID): List<ProviderExecution>
}
