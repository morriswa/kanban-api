package org.morriswa.kanban.repo

import org.morriswa.kanban.entity.TeamRoster
import org.springframework.data.repository.CrudRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface TeamRosterRepo : CrudRepository<TeamRoster, UUID> {
    fun existsByTeamIdAndUserId(
        teamId: UUID,
        userId: UUID,
    ): Boolean

    fun getAllByTeamId(teamId: UUID): List<TeamRoster>

    fun getAllByUserId(userId: UUID): List<TeamRoster>
}
