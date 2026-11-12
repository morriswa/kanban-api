package org.morriswa.kanban.events.entity

interface EntityState<T> {
    val events: List<DomainEvent>

    fun applyEvent(
        entity: T?,
        event: DomainEvent,
    ): T

    fun current(): T {
        var entity: T? = null
        for (eventInOrder in events) {
            entity = applyEvent(entity, eventInOrder)
        }
        return entity ?: throw RuntimeException("failed to build entity")
    }
}
