package org.morriswa.eventsourcing.stereotype

import org.morriswa.eventsourcing.entity.DomainEvent
import tools.jackson.databind.ObjectMapper

abstract class EntityState<T : Any>(
    val objectMapper: ObjectMapper,
    val events: List<DomainEvent>,
) {
    protected lateinit var entityState: T

    abstract fun applyEvent(event: DomainEvent)

    abstract fun evolve(event: DomainEvent): EntityState<T>

    fun getCurrentState(): T = entityState

    fun initializeState() {
        for (eventInOrder in events) {
            applyEvent(eventInOrder)
        }
    }

    init {
        initializeState()
    }
}
