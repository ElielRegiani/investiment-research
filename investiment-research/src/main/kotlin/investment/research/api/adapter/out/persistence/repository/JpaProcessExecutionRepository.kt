package investment.research.api.adapter.out.persistence.repository

import investment.research.api.adapter.out.persistence.entity.ProcessExecutionEntity
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import java.time.LocalDate
import java.util.Optional
import java.util.UUID

@Repository
interface JpaProcessExecutionRepository : JpaRepository<ProcessExecutionEntity, UUID> {
    fun findByExecutionDate(executionDate: LocalDate): Optional<ProcessExecutionEntity>

    @Query(
        """
        SELECT p FROM ProcessExecutionEntity p
        WHERE p.executionDate = :date AND p.status = 'COMPLETED'
        """,
    )
    fun findCompletedByDate(date: LocalDate): Optional<ProcessExecutionEntity>

    fun findAllByOrderByStartedAtDesc(pageable: Pageable): List<ProcessExecutionEntity>
}
