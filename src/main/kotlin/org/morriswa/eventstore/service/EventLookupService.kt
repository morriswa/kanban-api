package org.morriswa.eventstore.service

import org.morriswa.eventstore.entity.DomainEvent
import org.morriswa.eventstore.repo.DomainEventRepo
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
