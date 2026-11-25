package org.morriswa.kanban.repo

import org.morriswa.kanban.workitem.WorkItemIdNextId
import org.springframework.data.repository.CrudRepository
import java.util.UUID

interface WorkItemIdNextIdRepo : CrudRepository<WorkItemIdNextId, UUID> {
    fun getByBoardId(boardId: UUID): WorkItemIdNextId?
}
