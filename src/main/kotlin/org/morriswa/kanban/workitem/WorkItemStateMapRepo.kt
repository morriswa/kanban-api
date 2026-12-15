package org.morriswa.kanban.workitem

import org.springframework.data.repository.CrudRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface WorkItemStateMapRepo : CrudRepository<WorkItemStateMap, UUID> {
    fun getByBoardIdAndWorkItemId(
        boardId: UUID,
        workItemId: Int,
    ): WorkItemStateMap?
}
