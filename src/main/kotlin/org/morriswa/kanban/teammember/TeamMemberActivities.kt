package org.morriswa.kanban.teammember

import io.temporal.activity.ActivityInterface
import io.temporal.activity.ActivityMethod
import io.temporal.spring.boot.ActivityImpl
import org.morriswa.core.model.User
import org.morriswa.eventsourcing.service.EventDelivery
import org.morriswa.eventsourcing.service.EventLookupService
import org.morriswa.kanban.config.TemporalTaskQueues.Companion.TEAM_MEMBER_TASK_QUEUE
import org.morriswa.kanban.entity.TeamMemberId
import org.morriswa.kanban.entity.TeamMemberView
import org.morriswa.kanban.proxy.UserProxy
import org.morriswa.kanban.repo.TeamMemberViewRepo
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import tools.jackson.databind.ObjectMapper
import java.time.Instant
import java.util.UUID

@ActivityInterface
interface TeamMemberActivities {
    @ActivityMethod
    fun getUserByUserId(inviteeUserId: UUID): User?

    @ActivityMethod
    fun commitInviteTeamMemberEvent(event: InviteTeamMemberEvent): Instant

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

    @ActivityMethod
    fun getTeamMemberView(
        teamId: UUID,
        userId: UUID,
    ): TeamMemberView?
}

@Component
@ActivityImpl(taskQueues = [TEAM_MEMBER_TASK_QUEUE])
class TeamMemberActivitiesImpl(
    private val userProxy: UserProxy,
    private val eventDelivery: EventDelivery,
    private val eventLookupService: EventLookupService,
    private val objectMapper: ObjectMapper,
    private val teamMemberViews: TeamMemberViewRepo,
) : TeamMemberActivities {
    private val log = LoggerFactory.getLogger(javaClass)

    override fun getUserByUserId(inviteeUserId: UUID): User? = userProxy.getUser(inviteeUserId)

    override fun commitInviteTeamMemberEvent(event: InviteTeamMemberEvent): Instant {
        val stateId = TeamMemberId(event.teamId, event.inviteeUserId)
        eventDelivery.deliver("TeamMember", "USER_INVITED", stateId.toDomainEventStateId(), event)
        val events = eventLookupService.getEventLedger("TeamMember", stateId.toDomainEventStateId())
        val teamMemberState = TeamMemberState(objectMapper, events)
        val teamMemberView = teamMemberState.toView()
        teamMemberViews.save(teamMemberView)
        log.info(
            "Team member userId: ${event.initiatingUserId} invited user userId: ${event.inviteeUserId} to team teamId: ${event.teamId}",
        )
        return teamMemberView.dateInvited
    }

    override fun commitAcceptInviteEvent(
        teamId: UUID,
        inviteeUserId: UUID,
    ) {
        val stateId = TeamMemberId(teamId, inviteeUserId)
        log.info("Committing accept invite event for teamId: $teamId, userId: $inviteeUserId")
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

    override fun getTeamMemberView(
        teamId: UUID,
        userId: UUID,
    ): TeamMemberView? = teamMemberViews.getByTeamIdAndUserId(teamId, userId)
}
