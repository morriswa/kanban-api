package org.morriswa.kanban.dao

import org.morriswa.kanban.entity.WorkItemEvent
import org.morriswa.kanban.entity.WorkItemEventId
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.CrudRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface WorkItemEventRepo : CrudRepository<WorkItemEvent, WorkItemEventId> {
    fun getAllByBoardIdAndWorkItemId(
        boardId: UUID,
        workItemId: Int,
    ): List<WorkItemEvent>

    fun getAllByBoardId(boardId: UUID): List<WorkItemEvent>

    @Query("select COALESCE(max(workItemId) + 1, 1) from WorkItemEvent where boardId = :boardId")
    fun nextWorkItemIdForBoard(boardId: UUID): Int

    @Query("select COALESCE(max(eventId) + 1, 1) from WorkItemEvent where boardId = :boardId and workItemId = :workItemId")
    fun nextEventId(
        boardId: UUID,
        workItemId: Int,
    ): Int
}
