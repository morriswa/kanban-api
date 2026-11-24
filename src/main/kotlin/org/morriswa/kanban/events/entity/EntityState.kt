package org.morriswa.kanban.events.entity

interface EntityState<T> {
    val events: List<DomainEvent>
    var entityState: T?

    fun applyEvent(event: DomainEvent): EntityState<T>

    fun current(): T {
        for (eventInOrder in events) {
            applyEvent(eventInOrder)
        }
        return entityState ?: throw RuntimeException("failed to build entity")
    }
}
