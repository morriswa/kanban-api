package org.morriswa.kanban.service

import jakarta.transaction.Transactional
import org.morriswa.kanban.dao.WorkItemEventRepo
import org.morriswa.kanban.dao.WorkItemViewRepo
import org.morriswa.kanban.entity.WorkItemEvent
import org.morriswa.kanban.eventsourcedentity.WorkItemEventSourcedEntity
import org.morriswa.kanban.model.CreateWorkItemPayload
import org.morriswa.kanban.model.UpdateWorkItemPayload
import org.morriswa.kanban.model.toView
import org.springframework.stereotype.Service
import tools.jackson.databind.ObjectMapper
import java.util.UUID

@Service
class WorkItemLifecycleManager(
    private val workItemEvents: WorkItemEventRepo,
    private val workItemViews: WorkItemViewRepo,
    private val objectMapper: ObjectMapper,
) {
    @Transactional
    fun createItem(
        boardId: UUID,
        request: CreateWorkItemPayload,
    ) {
        val workItemId: Int = workItemEvents.nextWorkItemIdForBoard(boardId)
        workItemEvents.save(
            WorkItemEvent(
                boardId = boardId,
                workItemId = workItemId,
                eventId = 1,
                eventType = "TICKET_CREATED",
                data = objectMapper.valueToTree(request),
            ),
        )

        getWorkItemFromSource(boardId, workItemId)?.let {
            val view = it.applyEvents().toView()
            workItemViews.save(view)
        }
    }

    @Transactional
    fun updateItem(
        boardId: UUID,
        workItemId: Int,
        request: UpdateWorkItemPayload,
    ) {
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

        getWorkItemsFromSource(boardId).forEach { source ->
            val view = source.applyEvents().toView()
            workItemViews.save(view)
        }
    }

    fun getWorkItemFromSource(
        boardId: UUID,
        workItemId: Int,
    ): WorkItemEventSourcedEntity? {
        val workItemEvents =
            workItemEvents.getAllByBoardIdAndWorkItemId(boardId, workItemId)

        if (workItemEvents.isEmpty()) {
            return null
        }
        return WorkItemEventSourcedEntity(objectMapper, workItemEvents)
    }

    private fun getWorkItemsFromSource(boardId: UUID): List<WorkItemEventSourcedEntity> =
        workItemEvents
            .getAllByBoardId(boardId)
            .groupBy { it.workItemId }
            .values
            .map { events -> WorkItemEventSourcedEntity(objectMapper, events) }
}
