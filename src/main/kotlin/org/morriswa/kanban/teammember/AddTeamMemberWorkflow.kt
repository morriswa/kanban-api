package org.morriswa.kanban.teammember

import io.temporal.activity.ActivityOptions
import io.temporal.spring.boot.WorkflowImpl
import io.temporal.workflow.SignalMethod
import io.temporal.workflow.Workflow
import io.temporal.workflow.WorkflowInterface
import io.temporal.workflow.WorkflowMethod
import org.morriswa.kanban.entity.TeamMemberId
import java.time.Duration
import java.time.Instant

@WorkflowInterface
interface AddTeamMemberWorkflow {
    @WorkflowMethod
    fun invite(command: InviteTeamMemberCommand)

    @SignalMethod
    fun acceptInvite()

    @SignalMethod
    fun denyInvite()
}

@WorkflowImpl(taskQueues = ["TeamMemberTq"])
class AddTeamMemberWorkflowImpl : AddTeamMemberWorkflow {
    var status = "REQUESTED"
    var stateId: TeamMemberId? = null

    val activities: TeamMemberActivities =
        Workflow.newActivityStub(
            TeamMemberActivities::class.java,
            ActivityOptions
                .newBuilder()
                .setStartToCloseTimeout(Duration.ofSeconds(10))
                .build(),
        )

    override fun invite(command: InviteTeamMemberCommand) {
        val user = activities.getUserByEmail(command.newMemberEmail)
        val userId = user?.userId ?: throw IllegalArgumentException("User not found")
        val event =
            InviteTeamMemberEvent(
                initiatingUserId = command.userId,
                inviteeUserId = userId,
                inviteId = command.inviteId,
                teamId = command.teamId,
                message = command.message,
            )
        val dateInvited = activities.commitInviteTeamMemberEvent(command.teamId, userId, event)

        Workflow.await { status.startsWith("RESOLVED") || dateInvited.plus(Duration.ofDays(1)).isBefore(Instant.now()) }
        if (!status.startsWith("RESOLVED")) {
            activities.commitInviteExpiredEvent(requireNotNull(stateId).teamId, requireNotNull(stateId).userId)
            status = "RESOLVED_EXPIRED"
        }
    }

    override fun acceptInvite() {
        activities.commitAcceptInviteEvent(requireNotNull(stateId).teamId, requireNotNull(stateId).userId)
        status = "RESOLVED_ACCEPTED"
    }

    override fun denyInvite() {
        activities.commitDenyInviteEvent(requireNotNull(stateId).teamId, requireNotNull(stateId).userId)
        status = "RESOLVED_DENIED"
    }
}
