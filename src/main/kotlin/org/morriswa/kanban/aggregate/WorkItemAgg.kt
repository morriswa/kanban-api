package org.morriswa.kanban.aggregate

import org.morriswa.kanban.entity.WorkItemEvent
import org.morriswa.kanban.model.CreateWorkItemPayload
import org.morriswa.kanban.model.UpdateWorkItemPayload
import org.morriswa.kanban.model.WorkItemAggSum
import tools.jackson.databind.ObjectMapper
import java.util.UUID

class WorkItemAgg(
    val objectMapper: ObjectMapper,
    val workItemEvents: List<WorkItemEvent>,
) {
    fun sum(): WorkItemAggSum? {
        val events = workItemEvents.sortedBy { it.dateCommitted }

        if (events.isEmpty()) {
            return null
        }

        return build(events)
    }

    private fun applyEvent(
        workItem: WorkItemAggSum?,
        event: WorkItemEvent,
    ): WorkItemAggSum =
        when (event.eventType) {
            "TICKET_CREATED" -> {
                val payload: CreateWorkItemPayload = objectMapper.treeToValue(event.data, CreateWorkItemPayload::class.java)
                WorkItemAggSum(
                    boardId = event.boardId,
                    workItemId = event.workItemId,
                    status = payload.status,
                    title = payload.title,
                    description = payload.description,
                    dateCreated = event.dateCommitted,
                    createdBy = payload.createdBy,
                )
            }

            "TICKET_UPDATED" -> {
                val payload: UpdateWorkItemPayload = objectMapper.treeToValue(event.data, UpdateWorkItemPayload::class.java)
                if (workItem == null) throw RuntimeException("this should never happen")
                if (payload.clearFields.isNotEmpty()) {
                    payload.clearFields.forEach { fieldToClear ->
                        when (fieldToClear) {
                            "assignedTo" -> {
                                workItem.assignedTo = null
                            }

                            "title" -> {
                                workItem.title = null
                            }

                            "description" -> {
                                workItem.description = null
                            }
                        }
                    }
                    return workItem
                } else if (payload.field != null) {
                    when (payload.field) {
                        "status" -> {
                            workItem.status = payload.value as String
                        }

                        "assignedTo" -> {
                            workItem.assignedTo = UUID.fromString(payload.value as String)
                        }

                        "title" -> {
                            workItem.title = payload.value as String
                        }

                        "description" -> {
                            workItem.description = payload.value as String?
                        }
                    }
                    return workItem
                } else {
                    throw RuntimeException("we dont know what you want")
                }
            }

            else -> {
                throw IllegalArgumentException(event.eventType)
            }
        }

    private fun build(eventsInOrder: List<WorkItemEvent>): WorkItemAggSum? {
        var workItem: WorkItemAggSum? = null
        for (eventInOrder in eventsInOrder) {
            workItem = applyEvent(workItem, eventInOrder)
        }
        return workItem
    }
}
