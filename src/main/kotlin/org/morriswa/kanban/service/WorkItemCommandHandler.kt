package org.morriswa.kanban.service

import org.morriswa.kanban.dao.WorkItemStateRepo
import org.morriswa.kanban.dao.WorkItemViewRepo
import org.morriswa.kanban.entity.WorkItemStateEntity
import org.morriswa.kanban.events.entity.DomainEvent
import org.morriswa.kanban.events.service.EventDelivery
import org.morriswa.kanban.events.service.EventLookupService
import org.morriswa.kanban.eventsourcedentity.WorkItemState
import org.morriswa.kanban.model.CreateWorkItemCommand
import org.morriswa.kanban.model.CreateWorkItemEvent
import org.morriswa.kanban.model.UpdateWorkItemCommand
import org.morriswa.kanban.model.UpdateWorkItemEvent
import org.morriswa.kanban.model.toView
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import tools.jackson.databind.ObjectMapper
import java.util.UUID

@Service
class WorkItemCommandHandler(
//    private val workItemEvents: WorkItemEventRepo,
    private val workItemViews: WorkItemViewRepo,
    private val workItemState: WorkItemStateRepo,
    private val eventStream: EventDelivery,
    private val eventLookup: EventLookupService,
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
        val createWorkItemEvent =
            CreateWorkItemEvent(
                boardId = boardId,
                workItemId = workItemId,
                assignedTo = command.assignedTo,
                status = command.status,
                title = command.title,
                description = command.description,
                createdBy = command.createdBy,
            )
        eventStream.deliver(
            "WorkItem",
            "TICKET_CREATED",
            stateId(boardId, workItemId),
            createWorkItemEvent,
        )

        log.debug("Begin WorkItemView hydration for workItem: {} on board: {}", workItemId, boardId)
        getWorkItemFromSource(boardId, workItemId)?.let {
            val view = it.current().toView()
            workItemViews.save(view)
        }
        log.debug("Hydrated WorkItemView for workItem: {} on board: {}", workItemId, boardId)
    }

    fun updateItem(
        boardId: UUID,
        workItemId: Int,
        request: UpdateWorkItemCommand,
    ) {
        // TODO command validation
        val event =
            UpdateWorkItemEvent(
                clearFields = request.clearFields,
                field = request.field,
                value = request.value,
            )
        eventStream.deliver(
            eventDomain = "WorkItem",
            eventType = "TICKET_UPDATED",
            stateId =
                stateId(boardId, workItemId),
            event = event,
        )
        log.info("Committed TICKET_UPDATED event")

        getWorkItemsFromSource(boardId).forEach { source ->
            val view = source.current().toView()
            workItemViews.save(view)
        }
    }

    fun stateId(
        boardId: UUID,
        workItemId: Int,
    ): UUID =
        workItemState.getByBoardIdAndWorkItemId(boardId, workItemId)?.stateId
            ?: workItemState.save(WorkItemStateEntity(boardId = boardId, workItemId = workItemId)).stateId
            ?: throw RuntimeException("Failed to create state")

    fun getWorkItemFromSource(
        boardId: UUID,
        workItemId: Int,
    ): WorkItemState? {
        val workItemEvents =
            eventLookup.getEventLedger("WorkItem", stateId(boardId, workItemId))
        if (workItemEvents.isEmpty()) {
            return null
        }
        return WorkItemState(objectMapper, workItemEvents)
    }

    private fun getWorkItemsFromSource(boardId: UUID): List<WorkItemState> =
        workItemState.getAllByBoardId(boardId).map { it.stateId!! }.map { stateId ->
            WorkItemState(objectMapper, eventLookup.getEventLedger("WorkItem", stateId))
        }
}
