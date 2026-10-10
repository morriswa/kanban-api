package org.morriswa.kanban.service

import jakarta.transaction.Transactional
import org.morriswa.kanban.dao.KanbanBoardRepo
import org.morriswa.kanban.dao.WorkItemRepo
import org.morriswa.kanban.entity.KanbanBoard
import org.morriswa.kanban.entity.WorkItem
import org.morriswa.kanban.exception.ForbiddenRequestException
import org.springframework.stereotype.Service
import java.util.UUID
import kotlin.reflect.KMutableProperty
import kotlin.reflect.full.memberProperties

@Service
class KanbanService(
    private val kanbanBoards: KanbanBoardRepo,
    private val workItems: WorkItemRepo,
) {
    companion object {
        val WORK_ITEM_UPDATABLE_PROPERTIES = listOf("description", "status", "title")
    }

    fun createKanbanBoard(request: KanbanBoard): KanbanBoard = kanbanBoards.save(request)

    fun getUserKanbanBoards(userId: UUID): List<KanbanBoard> = kanbanBoards.getAllByUserId(userId)

    @Transactional
    fun createWorkItem(request: WorkItem): WorkItem {
        request.workItemId = workItems.nextWorkItemIdForBoard(request.boardId)
        return workItems.save(request)
    }

    fun getKanbanBoardWorkItems(
        userId: UUID,
        boardId: UUID,
    ): List<WorkItem> {
        // TODO access control
        return workItems.getAllByBoardId(boardId)
    }

    fun getWorkItem(
        boardId: UUID,
        workItemId: Long,
        userId: UUID,
    ): WorkItem? = workItems.getByBoardIdAndWorkItemId(boardId, workItemId)

    fun getKanbanBoard(
        boardId: UUID,
        userId: UUID,
    ): KanbanBoard? = kanbanBoards.getByBoardId(boardId)

    @Suppress("UNCHECKED_CAST")
    fun updateWorkItemField(
        userId: UUID,
        boardId: UUID,
        workItemId: Long,
        field: String,
        message: String,
    ) {
        if (!WORK_ITEM_UPDATABLE_PROPERTIES.contains(field)) {
            throw ForbiddenRequestException("not updatable field")
        }
        val board = kanbanBoards.getByBoardId(boardId)
        if (board?.userId != userId) {
            throw ForbiddenRequestException("not your board")
        }
        workItems.getByBoardIdAndWorkItemId(boardId, workItemId)?.let { workItem ->
            val field = workItem::class.memberProperties.firstOrNull { it.name == field } as? KMutableProperty<WorkItem>
            field?.setter?.call(workItem, message)
            workItems.save(workItem)
        }
    }
}
