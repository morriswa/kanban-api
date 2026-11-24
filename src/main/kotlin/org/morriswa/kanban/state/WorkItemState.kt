package org.morriswa.kanban.state

import org.morriswa.kanban.events.entity.DomainEvent
import org.morriswa.kanban.events.entity.EntityState
import org.morriswa.kanban.model.CreateWorkItemEvent
import org.morriswa.kanban.model.UpdateWorkItemEvent
import org.morriswa.kanban.model.WorkItem
import tools.jackson.databind.ObjectMapper
import java.util.UUID

class WorkItemState(
    val objectMapper: ObjectMapper,
    override val events: List<DomainEvent>,
    override var entityState: WorkItem? = null,
) : EntityState<WorkItem> {
    override fun applyEvent(event: DomainEvent): WorkItemState {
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
        return WorkItemState(objectMapper, events.toMutableList().also { it.addLast(event) }, entityState)
    }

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
        entityState?.let { entity ->
            entity.lastUpdated = event.dateCommitted!!
            if (payload.clearFields.isNotEmpty()) {
                payload.clearFields.forEach { fieldToClear ->
                    when (fieldToClear) {
                        "assignedTo" -> {
                            entity.assignedTo = null
                        }

                        "title" -> {
                            entity.title = null
                        }

                        "description" -> {
                            entity.description = null
                        }
                    }
                }
            } else if (payload.field != null) {
                when (payload.field) {
                    "status" -> {
                        entity.status = payload.value as String
                    }

                    "assignedTo" -> {
                        entity.assignedTo = UUID.fromString(payload.value as String)
                    }

                    "title" -> {
                        entity.title = payload.value as String
                    }

                    "description" -> {
                        entity.description = payload.value as String?
                    }
                }
            } else {
                throw RuntimeException("we dont know what you want")
            }
        }
    }
}
