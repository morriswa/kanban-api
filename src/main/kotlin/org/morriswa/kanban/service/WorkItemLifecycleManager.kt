package org.morriswa.kanban.service

import jakarta.transaction.Transactional
import org.morriswa.kanban.aggregate.WorkItemAgg
import org.morriswa.kanban.dao.WorkItemEventRepo
import org.morriswa.kanban.entity.WorkItemEvent
import org.morriswa.kanban.model.CreateWorkItemPayload
import org.morriswa.kanban.model.UpdateWorkItemPayload
import org.morriswa.kanban.model.WorkItemAggSum
import org.springframework.stereotype.Service
import tools.jackson.databind.ObjectMapper
import java.util.UUID

@Service
class WorkItemLifecycleManager(
    private val workItemEvents: WorkItemEventRepo,
    private val objectMapper: ObjectMapper,
) {
    @Transactional
    fun createItem(
        boardId: UUID,
        request: CreateWorkItemPayload,
    ): WorkItemAggSum? {
        val newWorkItemId = workItemEvents.nextWorkItemIdForBoard(boardId)
        workItemEvents.save(
            WorkItemEvent(
                boardId = boardId,
                workItemId = newWorkItemId,
                eventId = 1,
                eventType = "TICKET_CREATED",
                data = objectMapper.valueToTree(request),
            ),
        )
        return getWorkItem(boardId, newWorkItemId)
    }

    @Transactional
    fun updateItem(
        boardId: UUID,
        workItemId: Int,
        request: UpdateWorkItemPayload,
    ): WorkItemAggSum? {
        // TODO agg validation
        val newEventId = workItemEvents.nextEventId(boardId, workItemId)
        workItemEvents.save(
            WorkItemEvent(
                boardId = boardId,
                workItemId = workItemId,
                eventId = newEventId,
                eventType = "TICKET_UPDATED",
                data = objectMapper.valueToTree(request),
            ),
        )
        return getWorkItem(boardId, newEventId)
    }

    fun getWorkItems(boardId: UUID): List<WorkItemAggSum> {
        val workItemEventsOnBoard = workItemEvents.getAllByBoardId(boardId)
        val workItemIdToEvents = mutableMapOf<Int, MutableList<WorkItemEvent>>()
        for (workItemEvent in workItemEventsOnBoard) {
            val events = workItemIdToEvents[workItemEvent.workItemId]
            if (events != null) {
                events.addLast(workItemEvent)
            } else {
                workItemIdToEvents[workItemEvent.workItemId] = mutableListOf(workItemEvent)
            }
        }
        return workItemIdToEvents.mapNotNull { WorkItemAgg(objectMapper, it.value).sum() }
    }

    fun getWorkItem(
        boardId: UUID,
        workItemId: Int,
    ): WorkItemAggSum? {
        val workItemEvents = workItemEvents.getAllByBoardIdAndWorkItemId(boardId, workItemId)
        if (workItemEvents.isEmpty()) {
            return null
        }
        return WorkItemAgg(objectMapper, workItemEvents).sum() ?: throw RuntimeException("bad work item id $workItemId board $boardId")
    }
}
