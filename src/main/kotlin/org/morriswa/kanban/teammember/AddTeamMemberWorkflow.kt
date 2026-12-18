package org.morriswa.kanban.teammember

import io.temporal.activity.ActivityOptions
import io.temporal.spring.boot.WorkflowImpl
import io.temporal.workflow.QueryMethod
import io.temporal.workflow.SignalMethod
import io.temporal.workflow.Workflow
import io.temporal.workflow.WorkflowInterface
import io.temporal.workflow.WorkflowMethod
import org.morriswa.kanban.config.TemporalTaskQueues.Companion.TEAM_MEMBER_TASK_QUEUE
import java.time.Duration
import java.time.Instant
import java.util.UUID

@WorkflowInterface
interface AddTeamMemberWorkflow {
    @WorkflowMethod
    fun invite(command: InviteTeamMemberCommand)

    @SignalMethod
    fun acceptInvite()

    @SignalMethod
    fun denyInvite()

    @SignalMethod
    fun inviteExpired()

    @QueryMethod
    fun getWorkflowStatus(): String
}

@WorkflowImpl(taskQueues = [TEAM_MEMBER_TASK_QUEUE])
class AddTeamMemberWorkflowImpl : AddTeamMemberWorkflow {
    var status = "REQUESTED"
    var workflowId: UUID? = null
    var teamId: UUID? = null
    var userId: UUID? = null
    var dateInvited: Instant? = null

    val activities: TeamMemberActivities =
        Workflow.newActivityStub(
            TeamMemberActivities::class.java,
            ActivityOptions
                .newBuilder()
                .setTaskQueue(TEAM_MEMBER_TASK_QUEUE)
                .setStartToCloseTimeout(Duration.ofSeconds(10))
                .build(),
        )

    override fun invite(command: InviteTeamMemberCommand) {
        workflowId = command.inviteId
        teamId = command.teamId

        val user = activities.getUserByEmail(command.newMemberEmail)
        val inviteeUserId = user?.userId ?: throw IllegalArgumentException("User not found")
        userId = inviteeUserId

        val event =
            InviteTeamMemberEvent(
                initiatingUserId = command.userId,
                inviteeUserId = inviteeUserId,
                inviteId = command.inviteId,
                teamId = command.teamId,
                message = command.message,
            )
        dateInvited = activities.commitInviteTeamMemberEvent(event)

        Workflow.await { status.startsWith("RESOLVED") || dateInvited?.plus(Duration.ofDays(1))?.isBefore(Instant.now()) == true }
        if (!status.startsWith("RESOLVED")) {
            inviteExpired()
        }
    }

    override fun acceptInvite() {
        activities.commitAcceptInviteEvent(requireNotNull(teamId), requireNotNull(userId))
        status = "RESOLVED_ACCEPTED"
    }

    override fun denyInvite() {
        activities.commitDenyInviteEvent(requireNotNull(teamId), requireNotNull(userId))
        status = "RESOLVED_DENIED"
    }

    override fun inviteExpired() {
        activities.commitInviteExpiredEvent(requireNotNull(teamId), requireNotNull(userId))
        status = "RESOLVED_EXPIRED"
    }

    override fun getWorkflowStatus(): String = status
}
