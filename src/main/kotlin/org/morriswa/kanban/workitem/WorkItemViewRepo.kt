package org.morriswa.kanban.workitem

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
