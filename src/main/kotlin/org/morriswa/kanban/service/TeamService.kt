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
import org.morriswa.kanban.teammember.AddTeamMemberWorkflow
import org.morriswa.kanban.teammember.InviteTeamMemberCommand
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class TeamService(
    private val teams: TeamRepo,
    private val userProxy: UserProxy,
    private val teamMemberService: TeamMemberService,
    private val workflowClient: WorkflowClient,
) {
    private val log = LoggerFactory.getLogger(javaClass)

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
    ): Boolean = teamMemberService.isMember(teamId, userId) || teams.getByTeamId(teamId)?.userId == userId

    fun inviteMember(
        userId: UUID,
        teamId: UUID,
        newMemberEmail: String,
    ) {
        if (!userInTeam(userId, teamId)) {
            throw BadRequestException("User ID $userId does not exist in team $teamId roster")
        }

        val workflowId = UUID.randomUUID()
        val command =
            InviteTeamMemberCommand(
                userId = userId,
                teamId = teamId,
                newMemberEmail = newMemberEmail,
                inviteId = workflowId,
            )
        val workflow =
            workflowClient.newWorkflowStub(
                AddTeamMemberWorkflow::class.java,
                WorkflowOptions
                    .newBuilder()
                    .setWorkflowId("add-team-member-$workflowId")
                    .setTaskQueue(TEAM_MEMBER_TASK_QUEUE)
                    .build(),
            )
        log.info("Starting invite $workflowId")
        WorkflowClient.start { workflow.invite(command) }
    }

    fun getMembers(
        userId: UUID,
        teamId: UUID,
    ): List<User> {
        if (!userInTeam(userId, teamId)) {
            throw BadRequestException("User ID $userId does not exist in team $teamId roster")
        } else {
            val roster = teamMemberService.getAllByTeamId(teamId)
            val teamMemberIds = roster.map { it.userId }
            return userProxy.getUserAccounts(teamMemberIds)
        }
    }

    fun getTeams(userId: UUID): List<Team> {
        val usersTeams = teams.getAllByUserId(userId)
        val memberOfTeams =
            teamMemberService.getAllByUserId(userId).map {
                requireNotNull(it.teamId).let { teamId ->
                    teams.getByTeamId(teamId)
                        ?: throw RuntimeException("Team $teamId does not exist, but there are roster records...")
                }
            }
        return usersTeams + memberOfTeams
    }

    fun acceptInvite(
        userId: UUID,
        teamId: UUID,
    ) {
        val inviteId =
            teamMemberService.getInviteIdForTeamIdAndUserId(teamId, userId)
                ?: throw BadRequestException("No invite found for user $userId to team $teamId")
        val workflow =
            workflowClient.newWorkflowStub(
                AddTeamMemberWorkflow::class.java,
                "add-team-member-$inviteId",
            )
        workflow.acceptInvite()
    }

    fun denyInvite(
        userId: UUID,
        teamId: UUID,
    ) {
        val inviteId =
            teamMemberService.getInviteIdForTeamIdAndUserId(teamId, userId)
                ?: throw BadRequestException("No invite found for user $userId to team $teamId")
        val workflow =
            workflowClient.newWorkflowStub(
                AddTeamMemberWorkflow::class.java,
                "add-team-member-$inviteId",
            )
        workflow.denyInvite()
    }
}
