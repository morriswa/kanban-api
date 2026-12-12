package org.morriswa.kanban.spring.service

import org.morriswa.kanban.model.CreateWorkItemCommand
import org.morriswa.kanban.model.CreateWorkItemRequest
import org.morriswa.kanban.model.UpdateWorkItemCommand
import org.morriswa.kanban.model.WorkItem
import org.morriswa.kanban.model.toWire
import org.morriswa.kanban.repo.WorkItemViewRepo
import org.morriswa.kanban.workitem.WorkItemTransactionalCommandHandler
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class WorkItemService(
    private val workItemViews: WorkItemViewRepo,
    private val workItemCommandHandler: WorkItemTransactionalCommandHandler,
) {
    fun get(
        boardId: UUID,
        workItemId: Int,
    ): WorkItem? = workItemViews.getByBoardIdAndWorkItemId(boardId, workItemId)?.toWire()

    fun getAll(boardId: UUID): List<WorkItem> =
        workItemViews
            .getAllByBoardId(boardId)
            .map {
                it.toWire()
            }.sortedByDescending { it.lastUpdated }

    fun create(
        userId: UUID,
        boardId: UUID,
        request: CreateWorkItemRequest,
    ) {
        workItemCommandHandler.createItem(
            CreateWorkItemCommand(
                assignedTo = request.assignedTo,
                status = request.status ?: "todo",
                title = request.title,
                description = request.description,
                createdBy = userId,
                boardId = boardId,
            ),
        )
    }

    fun update(
        boardId: UUID,
        workItemId: Int,
        field: String,
        message: String,
    ) {
        workItemCommandHandler.updateItem(
            UpdateWorkItemCommand(
                boardId = boardId,
                workItemId = workItemId,
                field = field,
                value = message,
            ),
        )
    }
}
