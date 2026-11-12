package org.morriswa.kanban.repo

import org.morriswa.kanban.entity.WorkItemEntity
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.CrudRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface WorkItemRepo : CrudRepository<WorkItemEntity, UUID> {
    @Query("select COALESCE(max(workItemId) + 1, 1) from WorkItemEntity where boardId = :boardId")
    fun nextWorkItemIdForBoard(boardId: UUID): Long

    fun getAllByBoardId(boardId: UUID): List<WorkItemEntity>

    fun getByBoardIdAndWorkItemId(
        boardId: UUID,
        workItemId: Long,
    ): WorkItemEntity?

    fun deleteAllByBoardId(boardId: UUID)
}
