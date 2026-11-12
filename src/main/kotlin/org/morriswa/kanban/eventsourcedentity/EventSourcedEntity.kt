package org.morriswa.kanban.eventsourcedentity

interface EventSourcedEntity<T, V> {
    val events: List<V>

    fun applyEvent(
        entity: T?,
        event: V,
    ): T

    fun applyEvents(): T {
        var entity: T? = null
        for (eventInOrder in events) {
            entity = applyEvent(entity, eventInOrder)
        }
        return entity ?: throw RuntimeException("failed to build entity")
    }
}
