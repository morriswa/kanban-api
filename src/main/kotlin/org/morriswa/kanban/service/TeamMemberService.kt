package org.morriswa.kanban.service

import org.morriswa.kanban.entity.Team
import org.morriswa.kanban.entity.TeamMemberView
import org.morriswa.kanban.repo.TeamMemberViewRepo
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class TeamMemberService(
    private val teamMemberViewRepo: TeamMemberViewRepo,
) {
    fun isMember(
        teamId: UUID,
        userId: UUID,
    ): Boolean {
        val memberState = teamMemberViewRepo.getByTeamIdAndUserId(teamId, userId) ?: return false
        return memberState.status == "JOINED" && memberState.role == "DEFAULT"
    }

    fun getAllByTeamId(teamId: UUID): List<TeamMemberView> = emptyList()

    fun getAllByUserId(userId: UUID): List<Team> = emptyList()
}
