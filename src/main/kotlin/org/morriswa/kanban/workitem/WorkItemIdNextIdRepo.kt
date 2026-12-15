package org.morriswa.kanban.workitem

import org.springframework.data.repository.CrudRepository
import java.util.UUID

interface WorkItemIdNextIdRepo : CrudRepository<WorkItemIdNextId, UUID> {
    fun getByBoardId(boardId: UUID): WorkItemIdNextId?
}
