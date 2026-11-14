package org.morriswa.kanban.commandhandler

import jakarta.transaction.Transactional
import org.morriswa.kanban.entity.WorkItemId
import org.morriswa.kanban.entity.WorkItemStateMap
import org.morriswa.kanban.entity.WorkItemView
import org.morriswa.kanban.events.model.CommandHandler
import org.morriswa.kanban.events.service.EventDelivery
import org.morriswa.kanban.events.service.EventLookupService
import org.morriswa.kanban.model.CreateWorkItemCommand
import org.morriswa.kanban.model.CreateWorkItemEvent
import org.morriswa.kanban.model.UpdateWorkItemCommand
import org.morriswa.kanban.model.UpdateWorkItemEvent
import org.morriswa.kanban.model.toView
import org.morriswa.kanban.repo.WorkItemStateMapRepo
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
    private val workItemStateMap: WorkItemStateMapRepo,
    private val eventStream: EventDelivery,
    private val eventLookup: EventLookupService,
    private val workItemIds: WorkItemIdService,
    private val objectMapper: ObjectMapper,
) : CommandHandler<WorkItemState, WorkItemId> {
    private val log = LoggerFactory.getLogger(javaClass)

    @Transactional
    fun createItem(command: CreateWorkItemCommand) {
        log.debug("Received CreateWorkItemCommand on board: {}", command.boardId)
        val workItemId = workItemIds.next(command.boardId)
        withLock(WorkItemId(command.boardId, workItemId)) { stateId ->
            val event =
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
                event,
            )
            hydrateView(WorkItemId(event.boardId, event.workItemId))
        }
    }

    @Transactional
    fun updateItem(request: UpdateWorkItemCommand) {
        withLock(WorkItemId(request.boardId, request.workItemId)) { stateId ->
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
            hydrateView(WorkItemId(request.boardId, request.workItemId))
        }
    }

    fun hydrateView(id: WorkItemId): WorkItemView? {
        log.debug("Begin WorkItemView hydration for workItem: {} on board: {}", id.workItemId, id.boardId)
        return withState(id)?.let { state ->
            val view = state.current().toView()
            val hydratedView = workItemViews.save(view)
            log.info("Hydrated WorkItemView for workItem: {} on board: {}", id.workItemId, id.boardId)
            return hydratedView
        }
    }

    override fun <T> withLock(
        id: WorkItemId,
        execute: (UUID) -> T,
    ): T {
        val stateId =
            workItemStateMap.lock(id.boardId, id.workItemId) ?: run {
                workItemStateMap.save(WorkItemStateMap(boardId = id.boardId, workItemId = id.workItemId))
                workItemStateMap.lock(id.boardId, id.workItemId) ?: throw RuntimeException("Failed to acquire lock")
            }
        val returnable = execute(stateId)
        workItemStateMap.unlock(stateId)
        return returnable
    }

    override fun withStateId(id: WorkItemId): UUID? =
        workItemStateMap.getByBoardIdAndWorkItemId(id.boardId, id.workItemId)?.stateId
            ?: run {
                workItemStateMap.save(WorkItemStateMap(boardId = id.boardId, workItemId = id.workItemId))
                return workItemStateMap.getByBoardIdAndWorkItemId(id.boardId, id.workItemId)?.stateId
            }

    override fun withState(id: WorkItemId): WorkItemState? =
        withStateId(id)?.let { stateId ->
            val workItemEvents =
                eventLookup.getEventLedger("WorkItem", stateId)
            if (workItemEvents.isEmpty()) {
                return null
            }
            return WorkItemState(objectMapper, workItemEvents)
        }
}
