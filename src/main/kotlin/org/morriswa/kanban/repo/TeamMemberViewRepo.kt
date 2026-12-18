package org.morriswa.kanban.repo

import org.morriswa.kanban.entity.TeamMemberView
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface TeamMemberViewRepo : JpaRepository<TeamMemberView, UUID> {
    fun getByTeamIdAndUserId(
        teamId: UUID,
        userId: UUID,
    ): TeamMemberView?

    fun getAllByTeamId(teamId: UUID): List<TeamMemberView>

    fun getAllByUserId(userId: UUID): List<TeamMemberView>
}
