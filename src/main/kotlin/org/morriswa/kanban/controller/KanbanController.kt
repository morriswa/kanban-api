package org.morriswa.kanban.controller

import java.util.UUID
import org.morriswa.kanban.entity.KanbanBoard
import org.morriswa.kanban.entity.WorkItem
import org.morriswa.kanban.model.GenericMessage
import org.morriswa.kanban.service.KanbanService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
class KanbanController(
    private val service: KanbanService,
) {
    @PostMapping("/boards")
    fun createKanbanBoard(@RequestBody request: KanbanBoard): ResponseEntity<KanbanBoard> {
        return ResponseEntity.ok(service.createKanbanBoard(request));
    }

    @GetMapping("/boards")
    fun getUserKanbanBoards(@RequestParam userId: UUID): ResponseEntity<List<KanbanBoard>> {
        return ResponseEntity.ok(service.getUserKanbanBoards(userId));
    }

    @PostMapping("/workItems")
    fun createWorkItem(@RequestBody request: WorkItem): ResponseEntity<*> {
        service.createWorkItem(request)
        return ResponseEntity.ok().build<Any>()
    }

    @GetMapping("/workItems")
    fun getKanbanBoardWorkItems(@RequestParam userId: UUID, @RequestParam boardId: UUID): ResponseEntity<List<WorkItem>> {
        return ResponseEntity.ok(service.getKanbanBoardWorkItems(userId, boardId));
    }

    @PatchMapping("/board/{boardId}/item/{workItemId}/status")
    fun updateWorkItemStatus(@PathVariable boardId: UUID, @PathVariable workItemId: Long, @RequestParam transition: String): ResponseEntity<*> {
        service.updateWorkItemStatus(boardId, workItemId, transition);
        return ResponseEntity.noContent().build<Any>();
    }

    @GetMapping("/board/{boardId}/item/{workItemId}")
    fun getWorkItem(@PathVariable boardId: UUID, @PathVariable workItemId: Long, @RequestParam userId: UUID): ResponseEntity<WorkItem> {
        return service.getWorkItem(boardId, workItemId, userId)?.let {
            return ResponseEntity.ok(it)
        } ?: ResponseEntity.notFound().build();
    }

    @GetMapping("/board/{boardId}")
    fun getKanbanBoard(@PathVariable boardId: UUID, @RequestParam userId: UUID): ResponseEntity<KanbanBoard> {
        return service.getKanbanBoard(boardId, userId)?.let {
            return ResponseEntity.ok(it)
        } ?: ResponseEntity.notFound().build();
    }

    @PatchMapping("/board/{boardId}/item/{workItemId}/description")
    fun updateWorkItemStatus(
        @PathVariable boardId: UUID,
        @PathVariable workItemId: Long,
        @RequestParam userId: UUID,
        @RequestBody request: GenericMessage): ResponseEntity<*> {
        service.updateWorkItemDescription(userId, boardId, workItemId, request.message);
        return ResponseEntity.noContent().build<Any>();
    }

    @PatchMapping("/board/{boardId}/item/{workItemId}/{field}")
    fun updateWorkItemField(
        @PathVariable boardId: UUID,
        @PathVariable workItemId: Long,
        @PathVariable field: String,
        @RequestParam userId: UUID,
        @RequestBody request: GenericMessage): ResponseEntity<*> {
        service.updateWorkItemField(userId, boardId, workItemId, field, request.message);
        return ResponseEntity.noContent().build<Any>();
    }

}