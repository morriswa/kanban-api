package org.morriswa.kanban.controller

import org.morriswa.core.Headers
import org.morriswa.core.model.GenericMessage
import org.morriswa.kanban.entity.KanbanBoard
import org.morriswa.kanban.service.TeamBoardService
import org.morriswa.kanban.workitem.CreateWorkItemRequest
import org.morriswa.kanban.workitem.WorkItem
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
class TeamBoardsController(
    private val teamBoardService: TeamBoardService,
) {
    @GetMapping("/team/{teamId}/boards")
    fun getTeamBoard(
        @RequestHeader(Headers.USER_ID) userId: UUID,
        @PathVariable teamId: UUID,
    ): ResponseEntity<List<KanbanBoard>> = ResponseEntity.ok(teamBoardService.getBoards(userId, teamId))

    @PostMapping("/team/{teamId}/boards")
    fun createTeamBoards(
        @RequestHeader(Headers.USER_ID) userId: UUID,
        @PathVariable teamId: UUID,
        @RequestBody request: KanbanBoard,
    ): ResponseEntity<Void> {
        teamBoardService.createBoard(userId, teamId, request)
        return ResponseEntity.noContent().build()
    }

    @GetMapping("/team/{teamId}/board/{boardId}")
    fun getTeamBoard(
        @RequestHeader(Headers.USER_ID) userId: UUID,
        @PathVariable teamId: UUID,
        @PathVariable boardId: UUID,
    ): ResponseEntity<KanbanBoard> =
        teamBoardService.getBoard(userId, teamId, boardId)?.let { ResponseEntity.ok(it) } ?: ResponseEntity.notFound().build()

    @PatchMapping("/team/{teamId}/board/{boardId}/settings/{field}")
    fun updateTeamBoardSettings(
        @RequestHeader(Headers.USER_ID) userId: UUID,
        @PathVariable teamId: UUID,
        @PathVariable boardId: UUID,
        @PathVariable field: String,
        @RequestBody request: GenericMessage,
    ): ResponseEntity<Void> =
        teamBoardService.updateBoardSetting(userId, teamId, boardId, field, request)?.let {
            ResponseEntity.noContent().build()
        } ?: ResponseEntity.notFound().build()

    @GetMapping("/team/{teamId}/board/{boardId}/items")
    fun getKanbanBoardWorkItems(
        @RequestHeader(Headers.USER_ID) userId: UUID,
        @PathVariable teamId: UUID,
        @PathVariable boardId: UUID,
    ): ResponseEntity<List<WorkItem>> = teamBoardService.getKanbanBoardWorkItems(userId, teamId, boardId).let { ResponseEntity.ok(it) }

    @PostMapping("/team/{teamId}/board/{boardId}/items")
    fun createWorkItem(
        @RequestHeader(Headers.USER_ID) userId: UUID,
        @PathVariable teamId: UUID,
        @PathVariable boardId: UUID,
        @RequestBody request: CreateWorkItemRequest,
    ): ResponseEntity<Void> {
        teamBoardService.createWorkItem(userId, teamId, boardId, request)
        return ResponseEntity.noContent().build()
    }

    @GetMapping("/team/{teamId}/board/{boardId}/item/{workItemId}")
    fun getWorkItem(
        @RequestHeader(Headers.USER_ID) userId: UUID,
        @PathVariable teamId: UUID,
        @PathVariable boardId: UUID,
        @PathVariable workItemId: Int,
    ): ResponseEntity<Any> {
        return teamBoardService.getWorkItem(userId, teamId, boardId, workItemId)?.let {
            return ResponseEntity.ok(it)
        } ?: ResponseEntity.notFound().build()
    }

    @PatchMapping("/team/{teamId}/board/{boardId}/item/{workItemId}/{field}")
    fun updateWorkItemField(
        @RequestHeader(Headers.USER_ID) userId: UUID,
        @PathVariable teamId: UUID,
        @PathVariable boardId: UUID,
        @PathVariable workItemId: Int,
        @PathVariable field: String,
        @RequestBody request: GenericMessage,
    ): ResponseEntity<Void> {
        teamBoardService.updateWorkItemField(userId, teamId, boardId, workItemId, field, request.message)
        return ResponseEntity.noContent().build()
    }
}
