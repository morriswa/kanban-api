package org.morriswa.kanban.workitem

import org.morriswa.eventsourcing.entity.DomainEvent
import org.morriswa.eventsourcing.entity.EntityState
import org.morriswa.kanban.entity.WorkItemView
import org.morriswa.kanban.model.CreateWorkItemEvent
import org.morriswa.kanban.model.UpdateWorkItemEvent
import org.morriswa.kanban.model.WorkItem
import tools.jackson.databind.ObjectMapper
import java.util.UUID

class WorkItemState(
    objectMapper: ObjectMapper,
    events: List<DomainEvent>,
) : EntityState<WorkItem>(objectMapper, events) {
    override fun applyEvent(event: DomainEvent) {
        when (event.eventType) {
            "TICKET_CREATED" -> {
                handleTicketCreatedEvent(event)
            }

            "TICKET_UPDATED" -> {
                handleTicketUpdatedEvent(event)
            }

            else -> {
                throw IllegalArgumentException(event.eventType)
            }
        }
    }

    override fun evolve(event: DomainEvent): EntityState<WorkItem> =
        WorkItemState(
            objectMapper,
            events.toMutableList().also {
                it.addLast(event)
            },
        )

    fun toView(): WorkItemView =
        WorkItemView(
            boardId = entityState.boardId,
            workItemId = entityState.workItemId,
            status = entityState.status,
            title = entityState.title,
            description = entityState.description,
            assignedTo = entityState.assignedTo,
            dateCreated = entityState.dateCreated,
            createdBy = entityState.createdBy,
            lastUpdated = entityState.lastUpdated,
        )

    fun handleTicketCreatedEvent(event: DomainEvent) {
        val payload: CreateWorkItemEvent = objectMapper.treeToValue(event.data, CreateWorkItemEvent::class.java)
        entityState =
            WorkItem(
                boardId = payload.boardId,
                workItemId = payload.workItemId,
                status = payload.status,
                title = payload.title,
                description = payload.description,
                dateCreated = event.dateCommitted!!,
                createdBy = payload.createdBy,
                lastUpdated = event.dateCommitted!!,
            )
    }

    fun handleTicketUpdatedEvent(event: DomainEvent) {
        val payload: UpdateWorkItemEvent = objectMapper.treeToValue(event.data, UpdateWorkItemEvent::class.java)
        entityState.lastUpdated = event.dateCommitted!!
        if (payload.clearFields.isNotEmpty()) {
            payload.clearFields.forEach { fieldToClear ->
                when (fieldToClear) {
                    "assignedTo" -> {
                        entityState.assignedTo = null
                    }

                    "title" -> {
                        entityState.title = null
                    }

                    "description" -> {
                        entityState.description = null
                    }
                }
            }
        } else if (payload.field != null) {
            when (payload.field) {
                "status" -> {
                    entityState.status = payload.value as String
                }

                "assignedTo" -> {
                    entityState.assignedTo = UUID.fromString(payload.value as String)
                }

                "title" -> {
                    entityState.title = payload.value as String
                }

                "description" -> {
                    entityState.description = payload.value as String?
                }
            }
        } else {
            throw RuntimeException("we dont know what you want")
        }
    }
}
