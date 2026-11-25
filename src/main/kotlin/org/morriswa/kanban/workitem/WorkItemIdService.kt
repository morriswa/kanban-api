package org.morriswa.kanban.workitem

import jakarta.transaction.Transactional
import org.morriswa.kanban.entity.WorkItemIdNextId
import org.morriswa.kanban.repo.WorkItemIdNextIdRepo
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class WorkItemIdService(
    private val workItemIdNextIdRepo: WorkItemIdNextIdRepo,
) {
    @Transactional
    fun next(boardId: UUID): Int =
        workItemIdNextIdRepo.getByBoardId(boardId)?.let {
            val id = it.workItemId
            it.workItemId++
            workItemIdNextIdRepo.save(it)
            id
        } ?: run {
            workItemIdNextIdRepo.save(WorkItemIdNextId(boardId, 1))
            next(boardId)
        }
}
