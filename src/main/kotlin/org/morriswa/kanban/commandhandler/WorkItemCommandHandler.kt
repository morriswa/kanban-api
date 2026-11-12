package org.morriswa.kanban.commandhandler

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.morriswa.kanban.entity.WorkItemStateMap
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
) {
    private val log = LoggerFactory.getLogger(javaClass)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun createItem(command: CreateWorkItemCommand) {
        log.debug("Received CreateWorkItemCommand on board: {}", command.boardId)

        val workItemId = workItemIds.next(command.boardId)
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
            stateId(command.boardId, workItemId),
            createWorkItemEvent,
        )

        scope.launch {
            log.debug("Begin WorkItemView hydration for workItem: {} on board: {}", workItemId, command.boardId)
            getWorkItemFromSource(command.boardId, workItemId)?.let {
                val view = it.current().toView()
                withContext(Dispatchers.IO) {
                    workItemViews.save(view)
                }
            }
            log.debug("Hydrated WorkItemView for workItem: {} on board: {}", workItemId, command.boardId)
        }
    }

    fun updateItem(request: UpdateWorkItemCommand) {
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
                stateId(request.boardId, request.workItemId),
            event = event,
        )

        scope.launch {
            log.debug("Begin WorkItemView hydration for workItem: {} on board: {}", request.workItemId, request.boardId)
            getWorkItemsFromSource(request.boardId).forEach { source ->
                val view = source.current().toView()
                withContext(Dispatchers.IO) {
                    workItemViews.save(view)
                }
            }
            log.debug("Hydrated WorkItemView for workItem: {} on board: {}", request.workItemId, request.boardId)
        }
    }

    fun stateId(
        boardId: UUID,
        workItemId: Int,
    ): UUID =
        workItemStateMap.getByBoardIdAndWorkItemId(boardId, workItemId)?.stateId
            ?: workItemStateMap.save(WorkItemStateMap(boardId = boardId, workItemId = workItemId)).stateId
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
        workItemStateMap.getAllByBoardId(boardId).map { it.stateId!! }.map { stateId ->
            WorkItemState(objectMapper, eventLookup.getEventLedger("WorkItem", stateId))
        }
}
