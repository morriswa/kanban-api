package org.morriswa.kanban.teammember

import org.morriswa.eventsourcing.entity.DomainEvent
import org.morriswa.eventsourcing.stereotype.EntityState
import org.morriswa.kanban.entity.TeamMemberView
import tools.jackson.databind.ObjectMapper
import java.time.Instant

class TeamMemberState(
    objectMapper: ObjectMapper,
    events: List<DomainEvent>,
) : EntityState<TeamMember>(objectMapper, events) {
    override fun applyEvent(event: DomainEvent) {
        when (event.eventType) {
            "USER_INVITED" -> {
                handleInviteTeamMemberEvent(event)
            }

            "USER_ACCEPTED" -> {
                handleAcceptInviteEvent(event)
            }

            "USER_DENIED" -> {
                handleDenyInviteEvent(event)
            }

            "INVITE_EXPIRED" -> {
                handleDenyInviteEvent(event)
            }

            else -> {
                throw IllegalArgumentException(event.eventType)
            }
        }
    }

    override fun evolve(event: DomainEvent): EntityState<TeamMember> =
        TeamMemberState(
            objectMapper,
            events.toMutableList().also {
                it.addLast(event)
            },
        )

    fun toView(): TeamMemberView =
        TeamMemberView(
            teamId = entityState.teamId,
            userId = entityState.userId,
            role = entityState.role,
            status = entityState.status,
            dateJoined = entityState.dateJoined,
            dateInvited = entityState.dateInvited,
            invitedBy = entityState.invitedBy,
            inviteId = entityState.inviteId,
        )

    fun handleInviteTeamMemberEvent(event: DomainEvent) {
        val payload: InviteTeamMemberEvent = objectMapper.readValue(event.data, InviteTeamMemberEvent::class.java)
        entityState =
            TeamMember(
                teamId = payload.teamId,
                userId = payload.inviteeUserId,
                status = "INVITED",
                role = "INVITED",
                dateJoined = null,
                dateInvited = event.dateCommitted ?: Instant.now(),
                invitedBy = payload.initiatingUserId,
                inviteId = payload.inviteId,
            )
    }

    fun handleAcceptInviteEvent(event: DomainEvent) {
        entityState.dateJoined = event.dateCommitted ?: Instant.now()
        entityState.status = "ACCEPTED"
        entityState.role = "DEFAULT"
    }

    fun handleDenyInviteEvent(event: DomainEvent) {
        entityState.dateJoined = event.dateCommitted ?: Instant.now()
        entityState.status = "DENIED"
        entityState.role = "DENIED"
    }
}
