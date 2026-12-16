package org.morriswa.eventsourcing.repo

import org.morriswa.eventsourcing.entity.DomainEvent
import org.springframework.data.repository.CrudRepository
import java.util.UUID

interface DomainEventRepo : CrudRepository<DomainEvent, UUID> {
    fun getAllByEventDomainAndStateId(
        eventDomain: String,
        stateId: String,
    ): List<DomainEvent>
}
