package org.morriswa.kanban.team

import org.morriswa.eventsourcing.entity.DomainEvent
import org.morriswa.eventsourcing.stereotype.EntityState
import org.morriswa.kanban.entity.TeamRoster
import tools.jackson.databind.ObjectMapper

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

    fun toView(): TeamRoster =
        TeamRoster(
            teamId = entityState.teamId,
            userId = entityState.userId,
            dateCreated = entityState.dateJoined,
        )

    fun handleInviteTeamMemberEvent(event: DomainEvent) {
        val payload: InviteTeamMemberEvent = objectMapper.readValue(event.data, InviteTeamMemberEvent::class.java)
        entityState =
            TeamMember(
                teamId = payload.teamId,
                userId = payload.inviteeUserId,
                status = "INVITED",
                role = "INVITED",
            )
    }

    fun handleAcceptInviteEvent(event: DomainEvent) {
        entityState.dateJoined = requireNotNull(event.dateCommitted)
        entityState.status = "ACCEPTED"
        entityState.role = "DEFAULT"
    }

    fun handleDenyInviteEvent(event: DomainEvent) {
        entityState.dateJoined = requireNotNull(event.dateCommitted)
        entityState.status = "DENIED"
        entityState.role = "DENIED"
    }
}
