package org.morriswa.kanban.dao

import org.morriswa.kanban.entity.WorkItemEvent
import org.morriswa.kanban.entity.WorkItemEventId
import org.springframework.data.repository.CrudRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface WorkItemEventRepo : CrudRepository<WorkItemEvent, WorkItemEventId> {
    fun getAllByWorkItemId(workItemId: UUID): List<WorkItemEvent>
}
