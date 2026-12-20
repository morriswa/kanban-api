package org.morriswa.kanban.service

import io.temporal.client.WorkflowClient
import io.temporal.client.WorkflowOptions
import io.temporal.client.WorkflowStub
import org.morriswa.core.exception.BadRequestException
import org.morriswa.core.model.User
import org.morriswa.kanban.config.TemporalTaskQueues.Companion.TEAM_MEMBER_TASK_QUEUE
import org.morriswa.kanban.entity.Team
import org.morriswa.kanban.model.TeamWire
import org.morriswa.kanban.proxy.UserProxy
import org.morriswa.kanban.repo.TeamRepo
import org.morriswa.kanban.teammember.AddTeamMemberWorkflow
import org.morriswa.kanban.teammember.InviteTeamMemberEvent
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
        if (!teamMemberService.isMember(teamId, userId)) {
            throw BadRequestException("User ID $userId does not exist in team $teamId roster")
        } else {
            teams.getByTeamId(teamId)
        }

    fun inviteMember(
        userId: UUID,
        teamId: UUID,
        inviteeUserId: UUID,
    ) {
        if (!teamMemberService.isMember(teamId, userId)) {
            throw BadRequestException("User ID $userId does not exist in team $teamId roster")
        }
        if (teamMemberService.isMember(teamId, inviteeUserId)) {
            throw BadRequestException("User ID $inviteeUserId is a part of team $teamId roster")
        }

        val event =
            InviteTeamMemberEvent(
                initiatingUserId = userId,
                teamId = teamId,
                inviteeUserId = inviteeUserId,
            )
        val workflow =
            workflowClient.newWorkflowStub(
                AddTeamMemberWorkflow::class.java,
                WorkflowOptions
                    .newBuilder()
                    .setWorkflowId("add-team-member-$teamId-$inviteeUserId")
                    .setTaskQueue(TEAM_MEMBER_TASK_QUEUE)
                    .build(),
            )
        WorkflowClient.start { workflow.invite(event) }
    }

    fun getMembers(
        userId: UUID,
        teamId: UUID,
    ): List<User> {
        if (!teamMemberService.isMember(teamId, userId)) {
            throw BadRequestException("User ID $userId does not exist in team $teamId roster")
        } else {
            val teamMemberIds = teamMemberService.getAllByTeamId(teamId)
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
        val workflow =
            workflowClient.newWorkflowStub(
                AddTeamMemberWorkflow::class.java,
                "add-team-member-$teamId-$userId",
            )
        workflow.acceptInvite()
        WorkflowStub.fromTyped(workflow).getResult(Void::class.java)
    }

    fun denyInvite(
        userId: UUID,
        teamId: UUID,
    ) {
        val workflow =
            workflowClient.newWorkflowStub(
                AddTeamMemberWorkflow::class.java,
                "add-team-member-$teamId-$userId",
            )
        workflow.denyInvite()
        WorkflowStub.fromTyped(workflow).getResult(Void::class.java)
    }
}
