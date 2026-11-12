package org.morriswa.kanban.repo

import org.morriswa.kanban.entity.WorkItemId
import org.morriswa.kanban.entity.WorkItemView
import org.springframework.data.repository.CrudRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface WorkItemViewRepo : CrudRepository<WorkItemView, WorkItemId> {
    fun getAllByBoardId(boardId: UUID): List<WorkItemView>

    fun getByBoardIdAndWorkItemId(
        boardId: UUID,
        workItemId: Int,
    ): WorkItemView?
}
