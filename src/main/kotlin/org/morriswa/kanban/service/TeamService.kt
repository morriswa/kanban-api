package org.morriswa.kanban.service

import io.temporal.client.WorkflowClient
import io.temporal.client.WorkflowOptions
import org.morriswa.kanban.config.TemporalTaskQueues.Companion.TEAM_MEMBER_TASK_QUEUE
import org.morriswa.kanban.entity.Team
import org.morriswa.kanban.exception.BadRequestException
import org.morriswa.kanban.model.TeamWire
import org.morriswa.kanban.model.User
import org.morriswa.kanban.proxy.UserProxy
import org.morriswa.kanban.repo.TeamRepo
import org.morriswa.kanban.repo.TeamRosterRepo
import org.morriswa.kanban.team.AddTeamMemberWorkflow
import org.morriswa.kanban.team.InviteTeamMemberCommand
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class TeamService(
    private val teams: TeamRepo,
    private val teamRoster: TeamRosterRepo,
    private val userProxy: UserProxy,
    private val workflowClient: WorkflowClient,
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

    fun inviteMember(
        userId: UUID,
        teamId: UUID,
        newMemberEmail: String,
    ) {
        if (!userInTeam(userId, teamId)) {
            throw BadRequestException("User ID $userId does not exist in team $teamId roster")
        }
        val command =
            InviteTeamMemberCommand(
                userId = userId,
                teamId = teamId,
                newMemberEmail = newMemberEmail,
            )
        val workflowId = UUID.randomUUID()
        val workflow =
            workflowClient.newWorkflowStub(
                AddTeamMemberWorkflow::class.java,
                WorkflowOptions
                    .newBuilder()
                    .setWorkflowId("add-team-member-$workflowId")
                    .setTaskQueue(TEAM_MEMBER_TASK_QUEUE)
                    .build(),
            )
        WorkflowClient.start { workflow.invite(command) }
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
