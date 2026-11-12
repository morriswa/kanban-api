package org.morriswa.kanban.controller

import org.morriswa.kanban.commandhandler.WorkItemCommandHandler
import org.morriswa.kanban.exception.ForbiddenRequestException
import org.morriswa.kanban.model.CreateWorkItemCommand
import org.morriswa.kanban.repo.WorkItemRepo
import org.morriswa.kanban.service.KanbanService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/legacy/migration")
class MigrationController(
    private val kanbanService: KanbanService,
    private val legacyWorkItems: WorkItemRepo,
    private val workItemCommandHandler: WorkItemCommandHandler,
) {
    @PostMapping("/board/{boardId}")
    fun migrateBoard(
        @PathVariable boardId: UUID,
        @RequestHeader(Headers.USER_ID) userId: UUID,
    ): ResponseEntity<Void> {
        if (!kanbanService.userOwnsBoard(userId, boardId)) throw ForbiddenRequestException("bruh")
        val workItems = legacyWorkItems.getAllByBoardId(boardId)
        workItems.forEach { workItem ->
            workItemCommandHandler.createItem(
                CreateWorkItemCommand(
                    assignedTo = workItem.assignedTo,
                    status = workItem.status,
                    title = workItem.title,
                    description = workItem.description,
                    createdBy = userId,
                    boardId = boardId,
                ),
            )
        }
        return ResponseEntity.noContent().build()
    }
}
