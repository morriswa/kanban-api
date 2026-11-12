package org.morriswa.kanban.service

import org.morriswa.kanban.entity.Team
import org.morriswa.kanban.entity.TeamRoster
import org.morriswa.kanban.exception.BadRequestException
import org.morriswa.kanban.model.TeamWire
import org.morriswa.kanban.model.User
import org.morriswa.kanban.proxy.UserProxy
import org.morriswa.kanban.repo.TeamRepo
import org.morriswa.kanban.repo.TeamRosterRepo
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class TeamService(
    private val teams: TeamRepo,
    private val teamRoster: TeamRosterRepo,
    private val userProxy: UserProxy,
) {
    fun createTeam(
        userId: UUID,
        request: TeamWire,
    ) = request.teamName?.takeIf(String::isNotBlank)?.let { teamName ->
        teams.save(Team(userId = userId, teamName = teamName))
    } ?: throw BadRequestException("Team name is required")

    fun retrieveTeam(
        userId: UUID,
        teamId: UUID,
    ): Team? =
        if (!userInTeam(userId, teamId)) {
            throw BadRequestException("User ID $userId does not exist in team $teamId roster")
        } else {
            teams.getByTeamId(teamId)
        }

    fun userInTeam(
        userId: UUID,
        teamId: UUID,
    ): Boolean = teamRoster.existsByTeamIdAndUserId(teamId, userId) || teams.getByTeamId(teamId)?.userId == userId

    fun addMember(
        userId: UUID,
        teamId: UUID,
        newMemberEmail: String,
    ) {
        if (!userInTeam(userId, teamId)) {
            throw BadRequestException("User ID $userId does not exist in team $teamId roster")
        } else {
            userProxy.getUser(newMemberEmail)?.let {
                teamRoster.save(TeamRoster(teamId = teamId, userId = it.userId))
            } ?: throw BadRequestException("Could not find user with email $newMemberEmail")
        }
    }

    fun getMembers(
        userId: UUID,
        teamId: UUID,
    ): List<User> {
        if (!userInTeam(userId, teamId)) {
            throw BadRequestException("User ID $userId does not exist in team $teamId roster")
        } else {
            val roster = teamRoster.getAllByTeamId(teamId)
            val teamMemberIds = roster.map { it.userId }
            return userProxy.getUserAccounts(teamMemberIds)
        }
    }

    fun getTeams(userId: UUID): List<Team> {
        val usersTeams = teams.getAllByUserId(userId)
        val memberOfTeams =
            teamRoster.getAllByUserId(userId).map {
                it.teamId!!.let { teamId ->
                    teams.getByTeamId(teamId)
                        ?: throw RuntimeException("Team $teamId does not exist, but there are roster records...")
                }
            }
        return usersTeams + memberOfTeams
    }
}
