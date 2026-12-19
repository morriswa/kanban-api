package org.morriswa.kanban.controller

import org.morriswa.core.Headers
import org.morriswa.core.model.GenericMessage
import org.morriswa.kanban.entity.KanbanBoard
import org.morriswa.kanban.service.UserBoardService
import org.morriswa.kanban.workitem.CreateWorkItemRequest
import org.morriswa.kanban.workitem.WorkItem
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RequestMapping("/user")
@RestController
class UserBoardsController(
    private val service: UserBoardService,
) {
    @PostMapping("/boards")
    fun createKanbanBoard(
        @RequestHeader(Headers.USER_ID) userId: UUID,
        @RequestBody request: KanbanBoard,
    ): ResponseEntity<KanbanBoard> = ResponseEntity.ok(service.createKanbanBoard(request))

    @GetMapping("/boards")
    fun getUserKanbanBoards(
        @RequestHeader(Headers.USER_ID) userId: UUID,
    ): ResponseEntity<List<KanbanBoard>> = ResponseEntity.ok(service.getUserKanbanBoards(userId))

    @GetMapping("/board/{boardId}")
    fun getKanbanBoard(
        @PathVariable boardId: UUID,
        @RequestHeader(Headers.USER_ID) userId: UUID,
    ): ResponseEntity<KanbanBoard> {
        return service.getKanbanBoard(boardId, userId)?.let {
            return ResponseEntity.ok(it)
        } ?: ResponseEntity.notFound().build()
    }

    @DeleteMapping("/board/{boardId}")
    fun deleteBoard(
        @PathVariable boardId: UUID,
        @RequestHeader(Headers.USER_ID) userId: UUID,
    ): ResponseEntity<KanbanBoard> {
        service.deleteBoard(userId, boardId)
        return ResponseEntity.noContent().build()
    }

    @PatchMapping("/board/{boardId}/settings/{field}")
    fun updateKanbanBoardField(
        @PathVariable boardId: UUID,
        @PathVariable field: String,
        @RequestHeader(Headers.USER_ID) userId: UUID,
        @RequestBody request: GenericMessage,
    ): ResponseEntity<Void> =
        service.updateKanbanBoardField(userId, boardId, field, request.message)?.let {
            ResponseEntity.noContent().build()
        } ?: ResponseEntity.notFound().build()

    @GetMapping("/board/{boardId}/items")
    fun getKanbanBoardWorkItems(
        @PathVariable boardId: UUID,
        @RequestHeader(Headers.USER_ID) userId: UUID,
    ): ResponseEntity<List<WorkItem>> = ResponseEntity.ok(service.getKanbanBoardWorkItems(userId, boardId))

    @PostMapping("/board/{boardId}/items")
    fun createWorkItem(
        @PathVariable boardId: UUID,
        @RequestHeader(Headers.USER_ID) userId: UUID,
        @RequestBody request: CreateWorkItemRequest,
    ): ResponseEntity<Void> {
        service.createWorkItem(userId, boardId, request)
        return ResponseEntity.noContent().build()
    }

    @GetMapping("/board/{boardId}/item/{workItemId}")
    fun getWorkItem(
        @PathVariable boardId: UUID,
        @PathVariable workItemId: Int,
        @RequestHeader(Headers.USER_ID) userId: UUID,
    ): ResponseEntity<WorkItem> {
        return service.getWorkItem(boardId, workItemId, userId)?.let {
            return ResponseEntity.ok(it)
        } ?: ResponseEntity.notFound().build()
    }

    @PatchMapping("/board/{boardId}/item/{workItemId}/{field}")
    fun updateWorkItemField(
        @PathVariable boardId: UUID,
        @PathVariable workItemId: Int,
        @PathVariable field: String,
        @RequestHeader(Headers.USER_ID) userId: UUID,
        @RequestBody request: GenericMessage,
    ): ResponseEntity<Void> {
        service.updateWorkItemField(userId, boardId, workItemId, field, request.message)
        return ResponseEntity.noContent().build()
    }
}
