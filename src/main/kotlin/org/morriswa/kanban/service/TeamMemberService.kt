package org.morriswa.kanban.service

import org.morriswa.core.exception.BadRequestException
import org.morriswa.kanban.entity.TeamMemberView
import org.morriswa.kanban.proxy.UserProxy
import org.morriswa.kanban.repo.TeamMemberViewRepo
import org.morriswa.kanban.repo.TeamRepo
import org.morriswa.kanban.teammember.TeamInvite
import org.springframework.stereotype.Service
import java.time.Duration
import java.time.Instant
import java.util.UUID

@Service
class TeamMemberService(
    private val teamRepo: TeamRepo,
    private val teamMemberViewRepo: TeamMemberViewRepo,
    private val userProxy: UserProxy,
) {
    fun isMember(
        teamId: UUID,
        userId: UUID,
    ): Boolean {
        val ownerId = teamRepo.getByTeamId(teamId)?.userId
        if (ownerId == userId) return true
        val memberState = teamMemberViewRepo.getByTeamIdAndUserId(teamId, userId) ?: return false
        return memberState.status == "ACCEPTED" && memberState.role == "DEFAULT"
    }

    fun getAllByTeamId(teamId: UUID): List<UUID> =
        teamMemberViewRepo.getAllByTeamId(teamId).filter { it.status == "ACCEPTED" }.map { it.userId } +
            listOfNotNull(
                teamRepo.getByTeamId(teamId)?.userId,
            )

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

    fun getAllByUserId(userId: UUID): List<TeamMemberView> = teamMemberViewRepo.getAllByUserId(userId).filter { it.status == "ACCEPTED" }

    fun getAllInvites(userId: UUID): List<TeamInvite> {
        val teamMemberRecords = teamMemberViewRepo.getAllByUserId(userId)
        val validInviteRecords =
            teamMemberRecords.filter {
                it.status == "INVITED" &&
                    it.dateInvited.plus(Duration.ofDays(1)).isAfter(Instant.now())
            }
        return validInviteRecords.map {
            TeamInvite(
                inviteId = it.inviteId,
                teamId = requireNotNull(it.teamId),
                teamName = teamRepo.getByTeamId(requireNotNull(it.teamId))?.teamName ?: "unnamed team",
                dateInvited = it.dateInvited,
                invitedBy = it.invitedBy,
                invitedByEmail = userProxy.getUser(it.invitedBy)?.email ?: throw BadRequestException("failed to lookup user $userId"),
            )
        }
    }
}
