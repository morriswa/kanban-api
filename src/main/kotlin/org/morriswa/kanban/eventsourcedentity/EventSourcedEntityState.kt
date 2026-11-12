package org.morriswa.kanban.eventsourcedentity

interface EventSourcedEntityState<T, V> {
    val events: List<V>

    fun applyEvent(
        entity: T?,
        event: V,
    ): T

    fun current(): T {
        var entity: T? = null
        for (eventInOrder in events) {
            entity = applyEvent(entity, eventInOrder)
        }
        return entity ?: throw RuntimeException("failed to build entity")
    }
}
