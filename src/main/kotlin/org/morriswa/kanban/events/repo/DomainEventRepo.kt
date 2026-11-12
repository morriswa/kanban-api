package org.morriswa.kanban.events.repo

import org.morriswa.kanban.events.entity.DomainEvent
import org.springframework.data.repository.CrudRepository
import java.util.UUID

interface DomainEventRepo : CrudRepository<DomainEvent, UUID> {
    fun getAllByEventDomainAndStateId(
        eventDomain: String,
        stateId: UUID,
    ): List<DomainEvent>
}
