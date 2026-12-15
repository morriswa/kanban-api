package org.morriswa.eventsourcing.service

import jakarta.transaction.Transactional
import org.morriswa.eventsourcing.entity.DomainEvent
import org.morriswa.eventsourcing.model.Event
import org.morriswa.eventsourcing.repo.DomainEventRepo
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
    fun <T> deliver(
        eventDomain: String,
        eventType: String,
        stateId: UUID,
        event: T,
    ): DomainEvent {
        val persistedEvent =
            domainEvents.save(
                DomainEvent(
                    eventDomain = eventDomain,
                    eventType = eventType,
                    stateId = stateId,
                    data = om.writeValueAsString(event),
                ),
            )
        log.info("Committed {} event in domain {}", persistedEvent.eventType, persistedEvent.eventDomain)
        return persistedEvent
    }
}
