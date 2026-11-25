package org.morriswa.kanban.workitem

import org.morriswa.kanban.model.WorkItem
import org.morriswa.kanban.model.toWire
import org.morriswa.kanban.repo.WorkItemViewRepo
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class WorkItemQuery(
    private val workItemViews: WorkItemViewRepo,
) {
    fun getWorkItem(
        boardId: UUID,
        workItemId: Int,
    ): WorkItem? = workItemViews.getByBoardIdAndWorkItemId(boardId, workItemId)?.toWire()

    fun getWorkItems(boardId: UUID): List<WorkItem> =
        workItemViews
            .getAllByBoardId(boardId)
            .map {
                it.toWire()
            }.sortedByDescending { it.lastUpdated }
}
