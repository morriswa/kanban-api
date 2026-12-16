package org.morriswa.kanban.team

import io.temporal.activity.ActivityOptions
import io.temporal.spring.boot.WorkflowImpl
import io.temporal.workflow.SignalMethod
import io.temporal.workflow.Workflow
import io.temporal.workflow.WorkflowInterface
import io.temporal.workflow.WorkflowMethod
import org.morriswa.eventsourcing.service.EventDelivery
import org.morriswa.eventsourcing.service.EventLookupService
import org.morriswa.kanban.entity.TeamRosterId
import org.morriswa.kanban.repo.TeamRosterRepo
import tools.jackson.databind.ObjectMapper
import java.time.Duration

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
class AddTeamMemberWorkflowImpl(
    private val eventDelivery: EventDelivery,
    private val eventLookupService: EventLookupService,
    private val objectMapper: ObjectMapper,
    private val teamRosterRepository: TeamRosterRepo,
) : AddTeamMemberWorkflow {
    var status = "REQUESTED"
    var stateId: TeamRosterId? = null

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
        stateId = TeamRosterId(command.teamId, userId)
        val event =
            InviteTeamMemberEvent(
                initiatingUserId = command.userId,
                inviteeUserId = userId,
                teamId = command.teamId,
                message = command.message,
            )
        eventDelivery.deliver("TeamMember", "USER_INVITED", stateId!!.toDomainEventStateId(), event)

        Workflow.await { status.startsWith("RESOLVED") }
    }

    override fun acceptInvite() {
        val acceptEvent = AcceptInviteEvent()
        eventDelivery.deliver("TeamMember", "USER_ACCEPTED", stateId!!.toDomainEventStateId(), acceptEvent)
        val events = eventLookupService.getEventLedger("TeamMember", stateId!!.toDomainEventStateId())
        val teamMemberState = TeamMemberState(objectMapper, events)
        teamRosterRepository.save(teamMemberState.toView())
        status = "RESOLVED_ACCEPTED"
    }

    override fun denyInvite() {
        val denyEvent = AcceptInviteEvent()
        eventDelivery.deliver("TeamMember", "USER_DENIED", stateId!!.toDomainEventStateId(), denyEvent)
        val events = eventLookupService.getEventLedger("TeamMember", stateId!!.toDomainEventStateId())
        val teamMemberState = TeamMemberState(objectMapper, events)
        teamRosterRepository.delete(teamMemberState.toView())
        status = "RESOLVED_DENIED"
    }
}
