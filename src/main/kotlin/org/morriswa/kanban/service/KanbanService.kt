package org.morriswa.kanban.service

import jakarta.transaction.Transactional
import java.util.UUID
import org.morriswa.kanban.dao.KanbanBoardRepo
import org.morriswa.kanban.dao.WorkItemRepo
import org.morriswa.kanban.entity.KanbanBoard
import org.morriswa.kanban.entity.WorkItem
import org.springframework.stereotype.Service

@Service
class KanbanService(
    private val kanbanBoards: KanbanBoardRepo,
    private val workItems: WorkItemRepo
) {
    fun createKanbanBoard(request: KanbanBoard): KanbanBoard {
        return kanbanBoards.save(request);
    }

    fun getUserKanbanBoards(userId: UUID): List<KanbanBoard> {
        return kanbanBoards.getAllByUserId(userId);
    }

    @Transactional
    fun createWorkItem(request: WorkItem): WorkItem {
        request.workItemId = workItems.nextWorkItemIdForBoard(request.boardId)
        return workItems.save(request);
    }

    fun getKanbanBoardWorkItems(userId: UUID, boardId: UUID): List<WorkItem> {
        // TODO access control
        return workItems.getAllByBoardId(boardId);
    }

    fun updateWorkItemStatus(boardId: UUID, workItemId: Long, status: String) {
        workItems.getByBoardIdAndWorkItemId(boardId, workItemId)?.let { run {
            it.status = status
            workItems.save(it)
        }}
    }

    fun getWorkItem(boardId: UUID, workItemId: Long, userId: UUID): WorkItem? {
        return workItems.getByBoardIdAndWorkItemId(boardId, workItemId);
    }

    fun getKanbanBoard(boardId: UUID, userId: UUID): KanbanBoard? {
        return kanbanBoards.getByBoardId(boardId);
    }

    fun updateWorkItemDescription(userId: UUID, boardId: UUID, workItemId: Long, description: String) {
        workItems.getByBoardIdAndWorkItemId(boardId, workItemId)?.let { run {
            it.description = description
            workItems.save(it)
        }}
    }

    fun updateWorkItemField(userId: UUID, boardId: UUID, workItemId: Long, field: String, message: String) {

    }

}