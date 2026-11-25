package org.morriswa.eventsourcing.service

import org.morriswa.eventsourcing.entity.DomainEvent
import org.morriswa.eventsourcing.repo.DomainEventRepo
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
