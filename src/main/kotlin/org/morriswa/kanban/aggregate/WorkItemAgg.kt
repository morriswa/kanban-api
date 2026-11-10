package org.morriswa.kanban.aggregate

import org.morriswa.kanban.dao.WorkItemEventRepo
import org.morriswa.kanban.model.WorkItemWire
import org.springframework.stereotype.Component
import java.util.UUID

@Component
class WorkItemAgg(
    private val workItemEvent: WorkItemEventRepo,
) {
    fun get(workItemId: UUID): WorkItemWire? {
        val events = workItemEvent.getAllByWorkItemId(workItemId)

    }

    -
}
