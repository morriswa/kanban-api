package org.morriswa.kanban.teammember

import io.temporal.activity.ActivityInterface
import io.temporal.activity.ActivityMethod
import io.temporal.spring.boot.ActivityImpl
import org.morriswa.core.exception.BadRequestException
import org.morriswa.core.model.User
import org.morriswa.eventstore.service.EventDelivery
import org.morriswa.kanban.config.TemporalTaskQueues.Companion.TEAM_MEMBER_TASK_QUEUE
import org.morriswa.kanban.entity.TeamMemberId
import org.morriswa.kanban.entity.TeamMemberView
import org.morriswa.kanban.proxy.UserProxy
import org.morriswa.kanban.repo.TeamMemberViewRepo
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import java.time.Instant
import java.util.UUID

@ActivityInterface
interface TeamMemberActivities {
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
    private val teamMemberViews: TeamMemberViewRepo,
) : TeamMemberActivities {
    private val log = LoggerFactory.getLogger(javaClass)

    private fun getUserByUserId(inviteeUserId: UUID): User? = userProxy.getUser(inviteeUserId)

    override fun commitInviteTeamMemberEvent(event: InviteTeamMemberEvent): Instant {
        getUserByUserId(event.inviteeUserId) ?: throw IllegalArgumentException("User not found")
        val stateId = TeamMemberId(event.teamId, event.inviteeUserId)
        val domainEvent = eventDelivery.deliver("TeamMember", "USER_INVITED", stateId.toDomainEventStateId(), event)
        val existingView =
            teamMemberViews.getByTeamIdAndUserId(event.teamId, event.inviteeUserId)

        if (existingView != null) {
            existingView.dateInvited = requireNotNull(domainEvent.dateCommitted)
            existingView.role = "INVITED"
            existingView.status = "INVITED"
            existingView.invitedBy = event.initiatingUserId

            teamMemberViews.save(existingView)
            log.info(
                "Team member userId: ${event.initiatingUserId} RE-invited user userId: ${event.inviteeUserId} to team teamId: ${event.teamId}",
            )
            return existingView.dateInvited
        } else {
            val teamMemberView =
                TeamMemberView(
                    teamId = event.teamId,
                    userId = event.inviteeUserId,
                    role = "INVITED",
                    status = "INVITED",
                    dateJoined = null,
                    dateInvited = requireNotNull(domainEvent.dateCommitted),
                    invitedBy = event.initiatingUserId,
                )
            if (teamMemberView.status !=
                "INVITED"
            ) {
                throw BadRequestException("user ${event.inviteeUserId} has previously been invited to team ${event.teamId}")
            }
            teamMemberViews.save(teamMemberView)
            log.info(
                "Team member userId: ${event.initiatingUserId} invited user userId: ${event.inviteeUserId} to team teamId: ${event.teamId}",
            )
            return teamMemberView.dateInvited
        }
    }

    override fun commitAcceptInviteEvent(
        teamId: UUID,
        inviteeUserId: UUID,
    ) {
        val stateId = TeamMemberId(teamId, inviteeUserId)
        log.info("Committing accept invite event for teamId: $teamId, userId: $inviteeUserId")
        val domainEvent = eventDelivery.deliver("TeamMember", "USER_ACCEPTED", stateId.toDomainEventStateId(), "null")
        val teamMemberState =
            teamMemberViews.getByTeamIdAndUserId(teamId, inviteeUserId)
                ?: throw BadRequestException("user $inviteeUserId invite to team $teamId not found")
        if (teamMemberState.status !=
            "INVITED"
        ) {
            throw BadRequestException("user $inviteeUserId is not invited to team $teamId")
        }
        teamMemberState.dateJoined = requireNotNull(domainEvent.dateCommitted)
        teamMemberState.status = "ACCEPTED"
        teamMemberState.role = "DEFAULT"

        teamMemberViews.save(teamMemberState)
        log.info("Team member invite accepted for teamId: $teamId, userId: $inviteeUserId")
    }

    override fun commitDenyInviteEvent(
        teamId: UUID,
        inviteeUserId: UUID,
    ) {
        val stateId = TeamMemberId(teamId, inviteeUserId)
        log.info("Committing accept invite event for teamId: $teamId, userId: $inviteeUserId")
        val domainEvent = eventDelivery.deliver("TeamMember", "USER_DENIED", stateId.toDomainEventStateId(), "null")
        val teamMemberState =
            teamMemberViews.getByTeamIdAndUserId(teamId, inviteeUserId)
                ?: throw BadRequestException("user $inviteeUserId invite to team $teamId not found")
        if (teamMemberState.status !=
            "INVITED"
        ) {
            throw BadRequestException("user $inviteeUserId is not invited to team $teamId")
        }
        teamMemberState.dateJoined = requireNotNull(domainEvent.dateCommitted)
        teamMemberState.status = "DENIED"
        teamMemberState.role = "DENIED"

        teamMemberViews.save(teamMemberState)
        log.info("Team member invite accepted for teamId: $teamId, userId: $inviteeUserId")
    }

    override fun commitInviteExpiredEvent(
        teamId: UUID,
        inviteeUserId: UUID,
    ) {
        val stateId = TeamMemberId(teamId, inviteeUserId)
        log.info("Committing accept invite event for teamId: $teamId, userId: $inviteeUserId")
        val domainEvent = eventDelivery.deliver("TeamMember", "USER_INVITE_EXPIRED", stateId.toDomainEventStateId(), "null")
        val teamMemberState =
            teamMemberViews.getByTeamIdAndUserId(teamId, inviteeUserId)
                ?: throw BadRequestException("user $inviteeUserId invite to team $teamId not found")
        if (teamMemberState.status !=
            "INVITED"
        ) {
            throw BadRequestException("user $inviteeUserId is not invited to team $teamId")
        }
        teamMemberState.dateJoined = requireNotNull(domainEvent.dateCommitted)
        teamMemberState.status = "DENIED"
        teamMemberState.role = "DENIED"

        teamMemberViews.save(teamMemberState)
        log.info("Team member invite accepted for teamId: $teamId, userId: $inviteeUserId")
    }

    override fun getTeamMemberView(
        teamId: UUID,
        userId: UUID,
    ): TeamMemberView? = teamMemberViews.getByTeamIdAndUserId(teamId, userId)
}
