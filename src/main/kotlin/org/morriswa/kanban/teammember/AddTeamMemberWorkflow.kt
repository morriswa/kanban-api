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
    fun invite(event: InviteTeamMemberEvent)

    @SignalMethod
    fun acceptInvite()

    @SignalMethod
    fun denyInvite()

    @QueryMethod
    fun getWorkflowStatus(): String
}

@WorkflowImpl(taskQueues = [TEAM_MEMBER_TASK_QUEUE])
class AddTeamMemberWorkflowImpl : AddTeamMemberWorkflow {
    var status = "REQUESTED"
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

    override fun invite(event: InviteTeamMemberEvent) {
        teamId = event.teamId
        userId = event.inviteeUserId

        dateInvited = activities.commitInviteTeamMemberEvent(event)

        Workflow.await(Duration.ofDays(1)) { status.startsWith("RESOLVED") }
        if (!status.startsWith("RESOLVED")) {
            activities.commitInviteExpiredEvent(requireNotNull(teamId), requireNotNull(userId))
            status = "RESOLVED_EXPIRED"
        }
    }

    override fun acceptInvite() {
        Workflow.await { teamId != null && userId != null }
        activities.commitAcceptInviteEvent(requireNotNull(teamId), requireNotNull(userId))
        status = "RESOLVED_ACCEPTED"
    }

    override fun denyInvite() {
        Workflow.await { teamId != null && userId != null }
        activities.commitDenyInviteEvent(requireNotNull(teamId), requireNotNull(userId))
        status = "RESOLVED_DENIED"
    }

    override fun getWorkflowStatus(): String = status
}
