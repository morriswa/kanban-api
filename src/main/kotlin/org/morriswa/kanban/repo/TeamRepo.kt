package org.morriswa.kanban.repo

import org.morriswa.kanban.entity.Team
import org.springframework.data.repository.CrudRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface TeamRepo : CrudRepository<Team, UUID> {
    fun getByTeamIdAndUserId(
        teamId: UUID,
        userId: UUID,
    ): Team?

    fun getByTeamId(teamId: UUID): Team?

    fun getAllByUserId(userId: UUID): List<Team>
}
