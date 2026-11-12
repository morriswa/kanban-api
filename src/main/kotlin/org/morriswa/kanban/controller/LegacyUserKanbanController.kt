package org.morriswa.kanban.controller

import org.morriswa.kanban.entity.KanbanBoard
import org.morriswa.kanban.entity.WorkItemEntity
import org.morriswa.kanban.model.GenericMessage
import org.morriswa.kanban.model.WorkItemWire
import org.morriswa.kanban.service.KanbanService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@Deprecated("Original api, should be deleted after teams integration is complete")
@RequestMapping("/legacy/user")
@RestController
class LegacyUserKanbanController(
    private val service: KanbanService,
) {
    @PostMapping("/boards")
    fun createKanbanBoard(
        @RequestBody request: KanbanBoard,
    ): ResponseEntity<KanbanBoard> = ResponseEntity.ok(service.createKanbanBoard(request))

    @GetMapping("/boards")
    fun getUserKanbanBoards(
        @RequestParam userId: UUID,
    ): ResponseEntity<List<KanbanBoard>> = ResponseEntity.ok(service.getUserKanbanBoards(userId))

    @PostMapping("/workItems")
    fun createWorkItem(
        @RequestBody request: WorkItemWire,
        @RequestHeader(Headers.USER_ID) userId: UUID,
    ): ResponseEntity<Void> {
        service.createWorkItem(userId, request)
        return ResponseEntity.noContent().build()
    }

    @GetMapping("/workItems")
    fun getKanbanBoardWorkItems(
        @RequestParam userId: UUID,
        @RequestParam boardId: UUID,
    ): ResponseEntity<List<WorkItemEntity>> = ResponseEntity.ok(service.getKanbanBoardWorkItems(userId, boardId))

    @GetMapping("/board/{boardId}/item/{workItemId}")
    fun getWorkItem(
        @PathVariable boardId: UUID,
        @PathVariable workItemId: Long,
        @RequestParam userId: UUID,
    ): ResponseEntity<WorkItemEntity> {
        return service.getWorkItem(boardId, workItemId, userId)?.let {
            return ResponseEntity.ok(it)
        } ?: ResponseEntity.notFound().build()
    }

    @GetMapping("/board/{boardId}")
    fun getKanbanBoard(
        @PathVariable boardId: UUID,
        @RequestParam userId: UUID,
    ): ResponseEntity<KanbanBoard> {
        return service.getKanbanBoard(boardId, userId)?.let {
            return ResponseEntity.ok(it)
        } ?: ResponseEntity.notFound().build()
    }

    @PatchMapping("/board/{boardId}/item/{workItemId}/{field}")
    fun updateWorkItemField(
        @PathVariable boardId: UUID,
        @PathVariable workItemId: Long,
        @PathVariable field: String,
        @RequestParam userId: UUID,
        @RequestBody request: GenericMessage,
    ): ResponseEntity<Void> =
        service.updateWorkItemField(userId, boardId, workItemId, field, request.message)?.let {
            ResponseEntity.noContent().build()
        } ?: ResponseEntity.notFound().build()

    @DeleteMapping("/board/{boardId}")
    fun deleteBoard(
        @PathVariable boardId: UUID,
        @RequestHeader(Headers.USER_ID) userId: UUID,
    ): ResponseEntity<KanbanBoard> {
        service.deleteBoard(userId, boardId)
        return ResponseEntity.noContent().build()
    }

    @PatchMapping("/board/{boardId}/{field}")
    fun updateKanbanBoardField(
        @PathVariable boardId: UUID,
        @PathVariable field: String,
        @RequestHeader(Headers.USER_ID) userId: UUID,
        @RequestBody request: GenericMessage,
    ): ResponseEntity<Void> =
        service.updateKanbanBoardField(userId, boardId, field, request.message)?.let {
            ResponseEntity.noContent().build()
        } ?: ResponseEntity.notFound().build()
}
