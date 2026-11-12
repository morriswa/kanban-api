package org.morriswa.kanban.eventsourcedentity

import org.morriswa.kanban.entity.WorkItemEvent
import org.morriswa.kanban.model.CreateWorkItemCommand
import org.morriswa.kanban.model.UpdateWorkItemCommand
import org.morriswa.kanban.model.WorkItem
import tools.jackson.databind.ObjectMapper
import java.util.UUID

class WorkItemEventSourcedEntity(
    val objectMapper: ObjectMapper,
    override val events: List<WorkItemEvent>,
) : EventSourcedEntity<WorkItem, WorkItemEvent> {
    override fun applyEvent(
        entity: WorkItem?,
        event: WorkItemEvent,
    ): WorkItem =
        when (event.eventType) {
            "TICKET_CREATED" -> {
                handleTicketCreatedEvent(event)
            }

            "TICKET_UPDATED" -> {
                handleTicketUpdatedEvent(entity, event)
            }

            else -> {
                throw IllegalArgumentException(event.eventType)
            }
        }

    fun handleTicketCreatedEvent(event: WorkItemEvent): WorkItem {
        val payload: CreateWorkItemCommand = objectMapper.treeToValue(event.data, CreateWorkItemCommand::class.java)
        return WorkItem(
            boardId = event.boardId,
            workItemId = event.workItemId,
            status = payload.status,
            title = payload.title,
            description = payload.description,
            dateCreated = event.dateCommitted!!,
            createdBy = payload.createdBy,
            lastUpdated = event.dateCommitted!!,
        )
    }

    fun handleTicketUpdatedEvent(
        entity: WorkItem?,
        event: WorkItemEvent,
    ): WorkItem {
        val payload: UpdateWorkItemCommand = objectMapper.treeToValue(event.data, UpdateWorkItemCommand::class.java)
        if (entity == null) throw RuntimeException("this should never happen")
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
            return entity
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
            return entity
        } else {
            throw RuntimeException("we dont know what you want")
        }
    }
}
