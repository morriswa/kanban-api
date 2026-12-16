package org.morriswa.eventsourcing.service

import org.morriswa.eventsourcing.entity.DomainEvent
import org.morriswa.eventsourcing.repo.DomainEventRepo
import org.springframework.stereotype.Service

@Service
class EventLookupService(
    private val domainEvents: DomainEventRepo,
) {
    fun getEventLedger(
        eventDomain: String,
        stateId: String,
    ): List<DomainEvent> = domainEvents.getAllByEventDomainAndStateId(eventDomain, stateId).sortedBy { it.dateCommitted }
}
