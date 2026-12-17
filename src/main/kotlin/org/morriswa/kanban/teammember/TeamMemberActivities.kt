package org.morriswa.kanban.teammember

import io.temporal.activity.ActivityInterface
import io.temporal.activity.ActivityMethod
import io.temporal.spring.boot.ActivityImpl
import org.morriswa.eventsourcing.service.EventDelivery
import org.morriswa.eventsourcing.service.EventLookupService
import org.morriswa.kanban.config.TemporalTaskQueues.Companion.TEAM_MEMBER_TASK_QUEUE
import org.morriswa.kanban.entity.TeamMemberId
import org.morriswa.kanban.model.User
import org.morriswa.kanban.proxy.UserProxy
import org.morriswa.kanban.repo.TeamMemberViewRepo
import org.slf4j.LoggerFactory
import tools.jackson.databind.ObjectMapper
import java.time.Instant
import java.util.UUID

@ActivityInterface
interface TeamMemberActivities {
    @ActivityMethod
    fun getUserByEmail(email: String): User?

    @ActivityMethod
    fun commitInviteTeamMemberEvent(
        teamId: UUID,
        inviteeUserId: UUID,
        event: InviteTeamMemberEvent,
    ): Instant

    @ActivityMethod
    fun commitAcceptInviteEvent(
        teamId: UUID,
        inviteeUserId: UUID,
    )

    @ActivityMethod
    fun commitDenyInviteEvent(
        teamId: UUID,
        inviteeUserId: UUID,
    )

    @ActivityMethod
    fun commitInviteExpiredEvent(
        teamId: UUID,
        inviteeUserId: UUID,
    )
}

@ActivityImpl(taskQueues = [TEAM_MEMBER_TASK_QUEUE])
class TeamMemberActivitiesImpl(
    private val userProxy: UserProxy,
    private val eventDelivery: EventDelivery,
    private val eventLookupService: EventLookupService,
    private val objectMapper: ObjectMapper,
    private val teamMemberViews: TeamMemberViewRepo,
) : TeamMemberActivities {
    private val log = LoggerFactory.getLogger(javaClass)

    override fun getUserByEmail(email: String): User? = userProxy.getUser(email)

    override fun commitInviteTeamMemberEvent(
        teamId: UUID,
        inviteeUserId: UUID,
        event: InviteTeamMemberEvent,
    ): Instant {
        val stateId = TeamMemberId(teamId, inviteeUserId)
        eventDelivery.deliver("TeamMember", "USER_INVITED", stateId.toDomainEventStateId(), "null")
        val events = eventLookupService.getEventLedger("TeamMember", stateId.toDomainEventStateId())
        val teamMemberState = TeamMemberState(objectMapper, events)
        teamMemberViews.save(teamMemberState.toView())
        log.info("Team member userId: ${event.initiatingUserId} invited user userId: $inviteeUserId to team teamId: $teamId")
        return teamMemberState.getCurrentState().dateInvited
    }

    override fun commitAcceptInviteEvent(
        teamId: UUID,
        inviteeUserId: UUID,
    ) {
        val stateId = TeamMemberId(teamId, inviteeUserId)
        eventDelivery.deliver("TeamMember", "USER_ACCEPTED", stateId.toDomainEventStateId(), "null")
        val events = eventLookupService.getEventLedger("TeamMember", stateId.toDomainEventStateId())
        val teamMemberState = TeamMemberState(objectMapper, events)
        teamMemberViews.save(teamMemberState.toView())
        log.info("Team member invite accepted for teamId: $teamId, userId: $inviteeUserId")
    }

    override fun commitDenyInviteEvent(
        teamId: UUID,
        inviteeUserId: UUID,
    ) {
        val stateId = TeamMemberId(teamId, inviteeUserId)
        eventDelivery.deliver("TeamMember", "USER_DENIED", stateId.toDomainEventStateId(), "null")
        val events = eventLookupService.getEventLedger("TeamMember", stateId.toDomainEventStateId())
        val teamMemberState = TeamMemberState(objectMapper, events)
        teamMemberViews.save(teamMemberState.toView())
        log.info("Team member invite denied for teamId: $teamId, userId: $inviteeUserId")
    }

    override fun commitInviteExpiredEvent(
        teamId: UUID,
        inviteeUserId: UUID,
    ) {
        val stateId = TeamMemberId(teamId, inviteeUserId)
        eventDelivery.deliver("TeamMember", "INVITE_EXPIRED", stateId.toDomainEventStateId(), "null")
        val events = eventLookupService.getEventLedger("TeamMember", stateId.toDomainEventStateId())
        val teamMemberState = TeamMemberState(objectMapper, events)
        teamMemberViews.save(teamMemberState.toView())
        log.info("Team member invite expired for teamId: $teamId, userId: $inviteeUserId")
    }
}
