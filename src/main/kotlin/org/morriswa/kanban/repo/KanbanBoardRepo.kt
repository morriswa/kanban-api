package org.morriswa.kanban.repo

import org.morriswa.kanban.entity.KanbanBoard
import org.springframework.data.repository.CrudRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface KanbanBoardRepo : CrudRepository<KanbanBoard, UUID> {
    fun getAllByUserId(userId: UUID): List<KanbanBoard>

    fun getByBoardId(boardId: UUID): KanbanBoard?

    fun getByBoardIdAndTeamId(
        boardId: UUID,
        teamId: UUID,
    ): KanbanBoard?

    fun getAllByTeamId(teamId: UUID): List<KanbanBoard>

    fun deleteByUserIdAndBoardId(
        userId: UUID,
        boardId: UUID,
    )
}
