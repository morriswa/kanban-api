package org.morriswa.kanban.dao

import org.morriswa.kanban.entity.WorkItem
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.CrudRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface WorkItemRepo : CrudRepository<WorkItem, UUID> {
    @Query("select COALESCE(max(workItemId) + 1, 1) from WorkItem where boardId = :boardId")
    fun nextWorkItemIdForBoard(boardId: UUID): Long

    fun getAllByBoardId(boardId: UUID): List<WorkItem>

    fun getByBoardIdAndWorkItemId(
        boardId: UUID,
        workItemId: Long,
    ): WorkItem?

    fun deleteAllByBoardId(boardId: UUID)
}
