package org.morriswa.kanban.controller

import org.morriswa.kanban.entity.KanbanBoard
import org.morriswa.kanban.entity.WorkItem
import org.morriswa.kanban.model.WorkItemWire
import org.morriswa.kanban.service.TeamService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
class TeamBoardsController(
    private val teamService: TeamService,
) {
    @GetMapping("/team/{teamId}/boards")
    fun getTeamBoard(
        @RequestHeader(Headers.USER_ID) userId: UUID,
        @PathVariable teamId: UUID,
    ): ResponseEntity<List<KanbanBoard>> = ResponseEntity.ok(teamService.getBoards(userId, teamId))

    @PostMapping("/team/{teamId}/boards")
    fun createTeamBoards(
        @RequestHeader(Headers.USER_ID) userId: UUID,
        @PathVariable teamId: UUID,
        @RequestBody request: KanbanBoard,
    ) {
        teamService.createBoard(userId, teamId, request)
    }

    @GetMapping("/team/{teamId}/board/{boardId}")
    fun getTeamBoard(
        @RequestHeader(Headers.USER_ID) userId: UUID,
        @PathVariable teamId: UUID,
        @PathVariable boardId: UUID,
    ): ResponseEntity<KanbanBoard> =
        teamService.getBoard(userId, teamId, boardId)?.let { ResponseEntity.ok(it) } ?: ResponseEntity.notFound().build()

    @GetMapping("/team/{teamId}/board/{boardId}/items")
    fun getKanbanBoardWorkItems(
        @RequestHeader(Headers.USER_ID) userId: UUID,
        @PathVariable teamId: UUID,
        @PathVariable boardId: UUID,
    ): ResponseEntity<List<WorkItem>> =
        teamService.getKanbanBoardWorkItems(userId, teamId, boardId)?.let { ResponseEntity.ok(it) } ?: ResponseEntity.notFound().build()

    @PostMapping("/team/{teamId}/board/{boardId}/items")
    fun createWorkItem(
        @RequestHeader(Headers.USER_ID) userId: UUID,
        @PathVariable teamId: UUID,
        @PathVariable boardId: UUID,
        @RequestBody request: WorkItemWire,
    ): ResponseEntity<Void> {
        teamService.createWorkItem(userId, teamId, boardId, request)
        return ResponseEntity.noContent().build()
    }

    @GetMapping("/team/{teamId}/board/{boardId}/item/{workItemId}")
    fun getWorkItem(
        @RequestHeader(Headers.USER_ID) userId: UUID,
        @PathVariable teamId: UUID,
        @PathVariable boardId: UUID,
        @PathVariable workItemId: Long,
    ): ResponseEntity<WorkItem> {
        return teamService.getWorkItem(userId, teamId, boardId, workItemId)?.let {
            return ResponseEntity.ok(it)
        } ?: ResponseEntity.notFound().build()
    }
}
