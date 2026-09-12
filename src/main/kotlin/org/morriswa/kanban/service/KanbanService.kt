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
        request.workItemId = workItems.nextBoardId(request.boardId)
        return workItems.save(request);
    }

    fun getKanbanBoardWorkItems(userId: UUID, boardId: UUID): List<WorkItem> {
        return workItems.getAllByBoardId(boardId);
    }

}