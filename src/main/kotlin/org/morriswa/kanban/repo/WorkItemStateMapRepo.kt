package org.morriswa.kanban.repo

import org.morriswa.kanban.entity.WorkItemStateMap
import org.springframework.data.repository.CrudRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface WorkItemStateMapRepo : CrudRepository<WorkItemStateMap, UUID> {
    fun getByBoardIdAndWorkItemId(
        boardId: UUID,
        workItemId: Int,
    ): WorkItemStateMap?

    fun getAllByBoardId(boardId: UUID): List<WorkItemStateMap>
}
