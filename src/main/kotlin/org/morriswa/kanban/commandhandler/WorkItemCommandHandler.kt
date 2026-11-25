package org.morriswa.kanban.commandhandler

import jakarta.transaction.Transactional
import org.morriswa.eventsourcing.model.CommandHandler
import org.morriswa.eventsourcing.service.EventDelivery
import org.morriswa.eventsourcing.service.EventLookupService
import org.morriswa.kanban.entity.WorkItemId
import org.morriswa.kanban.entity.WorkItemStateMap
import org.morriswa.kanban.exception.BadRequestException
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
            val state = getState(stateId)
            if (state != null) {
                throw BadRequestException("bruh this work item already exists")
            }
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
            val committedEvent =
                eventStream.deliver(
                    "WorkItem",
                    "TICKET_CREATED",
                    stateId,
                    event,
                )
            val newItemCurrentState = WorkItemState(objectMapper, listOf(committedEvent)).getCurrentState()
            workItemViews.save(newItemCurrentState.toView())
            log.info("Hydrated WorkItemView for workItem: {} on board: {}", newItemCurrentState.workItemId, newItemCurrentState.boardId)
        }
    }

    @Transactional
    fun updateItem(request: UpdateWorkItemCommand) {
        withLock(WorkItemId(request.boardId, request.workItemId)) { stateId ->
            val state = getState(stateId)
            val event =
                UpdateWorkItemEvent(
                    clearFields = request.clearFields,
                    field = request.field,
                    value = request.value,
                )
            val committedEvent =
                eventStream.deliver(
                    eventDomain = "WorkItem",
                    eventType = "TICKET_UPDATED",
                    stateId = stateId,
                    event = event,
                )
            state?.evolve(committedEvent)?.let {
                val currentState = it.getCurrentState()
                workItemViews.save(currentState.toView())
                log.info("Hydrated WorkItemView for workItem: {} on board: {}", currentState.workItemId, currentState.boardId)
            }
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

    override fun getStateId(id: WorkItemId): UUID? =
        workItemStateMap.getByBoardIdAndWorkItemId(id.boardId, id.workItemId)?.stateId
            ?: run {
                workItemStateMap.save(WorkItemStateMap(boardId = id.boardId, workItemId = id.workItemId))
                return workItemStateMap.getByBoardIdAndWorkItemId(id.boardId, id.workItemId)?.stateId
            }

    override fun getState(stateId: UUID): WorkItemState? {
        val workItemEvents =
            eventLookup.getEventLedger("WorkItem", stateId)
        if (workItemEvents.isEmpty()) {
            return null
        }
        return WorkItemState(objectMapper, workItemEvents.toMutableList())
    }
}
