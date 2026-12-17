package org.morriswa.kanban.service

import org.morriswa.kanban.entity.Team
import org.morriswa.kanban.entity.TeamMemberView
import org.morriswa.kanban.exception.BadRequestException
import org.morriswa.kanban.repo.TeamMemberViewRepo
import org.springframework.stereotype.Service
import java.time.Duration
import java.time.Instant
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

    fun getInviteIdForTeamIdAndUserId(
        teamId: UUID,
        userId: UUID,
    ): UUID? {
        val memberView = teamMemberViewRepo.getByTeamIdAndUserId(teamId, userId) ?: return null
        if (
            memberView.dateInvited.plus(Duration.ofDays(1))?.isBefore(Instant.now()) == true
        ) {
            throw BadRequestException("Invite for user $userId to team $teamId has expired")
        }
        if (memberView.status != "INVITED") throw IllegalStateException("Invite for user $userId to team $teamId has gotten out of sync")
        return memberView.inviteId
    }
}
