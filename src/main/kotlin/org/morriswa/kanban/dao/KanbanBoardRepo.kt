package org.morriswa.kanban.dao

import java.util.UUID
import org.morriswa.kanban.entity.KanbanBoard
import org.springframework.data.repository.CrudRepository
import org.springframework.stereotype.Repository

@Repository
interface KanbanBoardRepo : CrudRepository<KanbanBoard, UUID> {
    fun getAllByUserId(userId: UUID): List<KanbanBoard>
    fun getByBoardId(boardId: UUID): KanbanBoard?
}