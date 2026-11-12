package org.morriswa.kanban.controller

import org.morriswa.kanban.entity.KanbanBoard
import org.morriswa.kanban.model.WorkItem
import org.morriswa.kanban.model.WorkItemWire
import org.morriswa.kanban.service.KanbanService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RequestMapping("/user")
@RestController
class UserKanbanController(
    private val service: KanbanService,
) {
    @PostMapping("/boards")
    fun createKanbanBoard(
        @RequestBody request: KanbanBoard,
    ): ResponseEntity<KanbanBoard> = ResponseEntity.ok(service.createKanbanBoard(request))

    @GetMapping("/boards")
    fun getUserKanbanBoards(
        @RequestHeader(Headers.USER_ID) userId: UUID,
    ): ResponseEntity<List<KanbanBoard>> = ResponseEntity.ok(service.getUserKanbanBoards(userId))

    @PostMapping("/board/{boardId}/items")
    fun createWorkItem(
        @PathVariable boardId: UUID,
        @RequestHeader(Headers.USER_ID) userId: UUID,
        @RequestBody request: WorkItemWire,
    ): ResponseEntity<Void> {
        service.createWorkItem(userId, boardId, request)
        return ResponseEntity.noContent().build()
    }

    @GetMapping("/board/{boardId}/items")
    fun getKanbanBoardWorkItems(
        @PathVariable boardId: UUID,
        @RequestHeader(Headers.USER_ID) userId: UUID,
    ): ResponseEntity<List<WorkItem>> = ResponseEntity.ok(service.getKanbanBoardWorkItems(userId, boardId))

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
}
