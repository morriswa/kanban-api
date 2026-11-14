package org.morriswa.kanban.events.model

import java.util.UUID

interface CommandHandler<S, T> {
    fun <R> withLock(
        id: T,
        execute: (UUID) -> R,
    ): R

    fun withState(id: T): S?

    fun withStateId(id: T): UUID?
}
