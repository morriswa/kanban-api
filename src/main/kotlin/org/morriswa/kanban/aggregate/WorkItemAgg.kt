package org.morriswa.kanban.aggregate

import org.morriswa.kanban.entity.WorkItemEvent
import org.morriswa.kanban.model.CreateWorkItemPayload
import org.morriswa.kanban.model.UpdateWorkItemPayload
import org.morriswa.kanban.model.WorkItemAggSum
import org.morriswa.kanban.model.WorkItemWire
import kotlin.reflect.KMutableProperty
import kotlin.reflect.full.memberProperties

class WorkItemAgg(
    val workItemEvents: List<WorkItemEvent>,
) {
    fun sum(): WorkItemAggSum? {
        val events = workItemEvents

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
                val payload = event.data as CreateWorkItemPayload
                WorkItemAggSum(
                    boardId = event.boardId,
                    workItemId = event.workItemId,
                    status = payload.status,
                    title = payload.title,
                    description = payload.description,
                    dateCreated = event.dateCommitted,
                )
            }

            "TICKET_UPDATED" -> {
                val payload = event.data as UpdateWorkItemPayload
                if (workItem == null) throw RuntimeException("this should never happen")
                if (payload.clearFields.isNotEmpty()) {
                    payload.clearFields.forEach { fieldToClear ->
                        val field =
                            workItem::class.memberProperties.firstOrNull {
                                it.name == fieldToClear
                            } as? KMutableProperty<WorkItemWire>
                        if (field?.setter == null) {
                            throw RuntimeException("for some reason we couldnt find or access the field $field")
                        }
                        field.setter.let {
                            it.call(null)
                            return workItem
                        }
                    }
                    return workItem
                } else if (payload.field != null) {
                    val field =
                        workItem::class.memberProperties.firstOrNull {
                            it.name == payload.field
                        } as? KMutableProperty<WorkItemWire>
                    if (field?.setter == null) {
                        throw RuntimeException("for some reason we couldnt find or access the field $field")
                    }
                    field.setter.let {
                        it.call(payload.value)
                        return workItem
                    }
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
