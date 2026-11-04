package org.morriswa.kanban.controller

import org.morriswa.kanban.entity.KanbanBoard
import org.morriswa.kanban.model.GenericMessage
import org.morriswa.kanban.service.KanbanService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RequestMapping("/user")
@RestController
class UserKanbanController(
    private val service: KanbanService,
) {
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
