package org.morriswa.kanban.events.service

import org.morriswa.kanban.events.entity.DomainEvent
import org.morriswa.kanban.events.repo.DomainEventRepo
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class EventLookupService(
    private val domainEvents: DomainEventRepo,
) {
    fun getEventLedger(
        eventDomain: String,
        stateId: UUID,
    ): List<DomainEvent> = domainEvents.getAllByEventDomainAndStateId(eventDomain, stateId).sortedBy { it.dateCommitted }
}
