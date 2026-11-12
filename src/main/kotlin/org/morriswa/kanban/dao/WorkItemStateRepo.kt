package org.morriswa.kanban.dao

import org.morriswa.kanban.entity.WorkItemStateEntity
import org.springframework.data.repository.CrudRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface WorkItemStateRepo : CrudRepository<WorkItemStateEntity, UUID> {
    fun getByBoardIdAndWorkItemId(
        boardId: UUID,
        workItemId: Int,
    ): WorkItemStateEntity?

    fun getAllByBoardId(boardId: UUID): List<WorkItemStateEntity>
}
