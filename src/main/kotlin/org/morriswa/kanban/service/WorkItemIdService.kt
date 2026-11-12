package org.morriswa.kanban.service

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
    fun next(boardId: UUID): Int {
        return workItemIdNextIdRepo.getByBoardId(boardId)?.let {
            val id = it.workItemId
            it.workItemId++
            workItemIdNextIdRepo.save(it)
            return@let id
        } ?: run {
            workItemIdNextIdRepo.save(WorkItemIdNextId(boardId, 1))
            return next(boardId)
        }
    }
}
