package org.morriswa.kanban.events.service

import jakarta.transaction.Transactional
import org.morriswa.kanban.entity.WorkItemStateEntity
import org.morriswa.kanban.events.entity.DomainEvent
import org.morriswa.kanban.events.model.Event
import org.morriswa.kanban.events.repo.DomainEventRepo
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import tools.jackson.databind.ObjectMapper
import java.util.UUID

@Service
class EventDelivery(
    private val domainEvents: DomainEventRepo,
    private val om: ObjectMapper,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    @Transactional
    fun deliver(
        eventDomain: String,
        eventType: String,
        stateId: UUID,
        event: Event,
    ): DomainEvent {
        val persistedEvent =
            domainEvents.save(
                DomainEvent(
                    eventDomain = eventDomain,
                    eventType = eventType,
                    stateId = stateId,
                    data = om.valueToTree(event),
                ),
            )
        log.info("Committed {} event in domain {}", persistedEvent.eventType, persistedEvent.eventDomain)
        return persistedEvent
    }
}
