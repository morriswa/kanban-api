package org.morriswa.eventsourcing.stereotype

import java.util.UUID

interface TransactionalCommandHandler<S, T> {
    fun <R> withLock(
        id: T,
        execute: (UUID) -> R,
    ): R

    fun getState(stateId: UUID): S?

    fun getStateId(id: T): UUID?

    fun getState(id: T): S? = getStateId(id)?. let { getState(it) }
}
