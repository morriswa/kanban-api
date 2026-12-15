package org.morriswa.kanban.repo

import jakarta.persistence.LockModeType
import org.morriswa.kanban.workitem.WorkItemStateMap
import org.springframework.data.jpa.repository.Lock
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.CrudRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface WorkItemStateMapRepo : CrudRepository<WorkItemStateMap, UUID> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select stateId from WorkItemStateMap where boardId = :boardId and workItemId = :workItemId")
    fun lock(
        boardId: UUID,
        workItemId: Int,
    ): UUID?

    fun getByBoardIdAndWorkItemId(
        boardId: UUID,
        workItemId: Int,
    ): WorkItemStateMap?
}
