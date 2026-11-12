package org.morriswa.kanban.commandhandler

import jakarta.transaction.Transactional
import org.morriswa.kanban.entity.WorkItemStateMap
import org.morriswa.kanban.events.service.EventDelivery
import org.morriswa.kanban.events.service.EventLookupService
import org.morriswa.kanban.model.CreateWorkItemCommand
import org.morriswa.kanban.model.CreateWorkItemEvent
import org.morriswa.kanban.model.UpdateWorkItemCommand
import org.morriswa.kanban.model.UpdateWorkItemEvent
import org.morriswa.kanban.model.toView
import org.morriswa.kanban.repo.WorkItemLockRepo
import org.morriswa.kanban.repo.WorkItemViewRepo
import org.morriswa.kanban.service.WorkItemIdService
import org.morriswa.kanban.state.WorkItemState
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import tools.jackson.databind.ObjectMapper
import java.util.UUID

@Service
class WorkItemCommandHandler(
    private val workItemViews: WorkItemViewRepo,
    private val workItemStateMap: WorkItemLockRepo,
    private val eventStream: EventDelivery,
    private val eventLookup: EventLookupService,
    private val workItemIds: WorkItemIdService,
    private val objectMapper: ObjectMapper,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    @Transactional
    fun createItem(command: CreateWorkItemCommand) {
        log.debug("Received CreateWorkItemCommand on board: {}", command.boardId)
        val workItemId = workItemIds.next(command.boardId)
        val stateId = lockWorkItem(command.boardId, workItemId)
        val createWorkItemEvent =
            CreateWorkItemEvent(
                boardId = command.boardId,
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
            stateId,
            createWorkItemEvent,
        )

        log.debug("Begin WorkItemView hydration for workItem: {} on board: {}", workItemId, command.boardId)
        getWorkItemFromSource(command.boardId, workItemId)?.let {
            val view = it.current().toView()
            workItemViews.save(view)
        }
        log.info("Hydrated WorkItemView for workItem: {} on board: {}", workItemId, command.boardId)
    }

    @Transactional
    fun updateItem(request: UpdateWorkItemCommand) {
        val stateId = lockWorkItem(request.boardId, request.workItemId)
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
            stateId = stateId,
            event = event,
        )

        log.debug("Begin WorkItemView hydration for workItem: {} on board: {}", request.workItemId, request.boardId)
        getWorkItemFromSource(request.boardId, request.workItemId)?.let { source ->
            val view = source.current().toView()
            workItemViews.save(view)
        }
        log.info("Hydrated WorkItemView for workItem: {} on board: {}", request.workItemId, request.boardId)
    }

    fun lockWorkItem(
        boardId: UUID,
        workItemId: Int,
    ): UUID =
        workItemStateMap.lock(boardId, workItemId)
            ?: run {
                workItemStateMap.save(WorkItemStateMap(boardId = boardId, workItemId = workItemId))
                return workItemStateMap.lock(boardId, workItemId) ?: throw RuntimeException("Failed to create state")
            }

    fun getWorkItemFromSource(
        boardId: UUID,
        workItemId: Int,
    ): WorkItemState? {
        val workItemEvents =
            eventLookup.getEventLedger("WorkItem", lockWorkItem(boardId, workItemId))
        if (workItemEvents.isEmpty()) {
            return null
        }
        return WorkItemState(objectMapper, workItemEvents)
    }
}
