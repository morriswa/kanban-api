package org.morriswa.kanban.service

import jakarta.transaction.Transactional
import org.morriswa.kanban.dao.WorkItemEventRepo
import org.morriswa.kanban.dao.WorkItemViewRepo
import org.morriswa.kanban.entity.WorkItemEvent
import org.morriswa.kanban.eventsourcedentity.WorkItemEventSourcedEntity
import org.morriswa.kanban.model.CreateWorkItemCommand
import org.morriswa.kanban.model.UpdateWorkItemCommand
import org.morriswa.kanban.model.toView
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import tools.jackson.databind.ObjectMapper
import java.util.UUID

@Service
class WorkItemCommandHandler(
    private val workItemEvents: WorkItemEventRepo,
    private val workItemViews: WorkItemViewRepo,
    private val eventStream: WorkItemEventDelivery,
    private val workItemIds: WorkItemIdService,
    private val objectMapper: ObjectMapper,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    fun createItem(
        boardId: UUID,
        command: CreateWorkItemCommand,
    ) {
        log.debug("Received CreateWorkItemCommand on board: {}", boardId)

        val workItemId = workItemIds.next(boardId)
        eventStream.deliver(
            WorkItemEvent(
                boardId = boardId,
                workItemId = workItemId,
                eventType = "TICKET_CREATED",
                data = objectMapper.valueToTree(command),
            ),
        )

        log.debug("Begin WorkItemView hydration for workItem: {} on board: {}", workItemId, boardId)
        getWorkItemFromSource(boardId, workItemId)?.let {
            val view = it.applyEvents().toView()
            workItemViews.save(view)
        }
        log.debug("Hydrated WorkItemView for workItem: {} on board: {}", workItemId, boardId)
    }

    @Transactional
    fun updateItem(
        boardId: UUID,
        workItemId: Int,
        request: UpdateWorkItemCommand,
    ) {
        // TODO agg validation
        workItemEvents.save(
            WorkItemEvent(
                boardId = boardId,
                workItemId = workItemId,
                eventType = "TICKET_UPDATED",
                data = objectMapper.valueToTree(request),
            ),
        )
        log.info("Committed TICKET_UPDATED event")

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
