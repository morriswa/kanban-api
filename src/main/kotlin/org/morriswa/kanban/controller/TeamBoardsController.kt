package org.morriswa.kanban.controller

import org.morriswa.kanban.entity.KanbanBoard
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
    fun getTeamBoards(
        @RequestHeader(Headers.USER_ID) userId: UUID,
        @PathVariable teamId: UUID,
    ): ResponseEntity<List<KanbanBoard>> = ResponseEntity.ok(teamService.getBoards(userId, teamId))

    @PostMapping("/team/{teamId}/boards")
    fun createTeamBoard(
        @RequestHeader(Headers.USER_ID) userId: UUID,
        @PathVariable teamId: UUID,
        @RequestBody request: KanbanBoard,
    ) {
        teamService.createBoard(userId, teamId, request)
    }
}
