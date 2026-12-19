package org.morriswa.kanban.controller

import org.morriswa.core.Headers
import org.morriswa.core.model.User
import org.morriswa.kanban.entity.Team
import org.morriswa.kanban.model.TeamWire
import org.morriswa.kanban.service.TeamService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
class TeamsController(
    private val teamService: TeamService,
) {
    @PostMapping("/teams")
    fun createTeam(
        @RequestHeader(Headers.USER_ID) userId: UUID,
        @RequestBody request: TeamWire,
    ): ResponseEntity<Void> {
        teamService.createTeam(userId, request)
        return ResponseEntity.noContent().build()
    }

    @GetMapping("/teams")
    fun getUsersTeams(
        @RequestHeader(Headers.USER_ID) userId: UUID,
    ): ResponseEntity<List<Team>> = ResponseEntity.ok(teamService.getTeams(userId))

    @PostMapping("/team/{teamId}/invite")
    fun inviteMember(
        @RequestHeader(Headers.USER_ID) userId: UUID,
        @PathVariable teamId: UUID,
        @RequestParam inviteeUserId: UUID,
    ): ResponseEntity<Void> {
        teamService.inviteMember(userId, teamId, inviteeUserId)
        return ResponseEntity.noContent().build()
    }

    @PostMapping("/team/{teamId}/accept-invite")
    fun acceptInvite(
        @RequestHeader(Headers.USER_ID) userId: UUID,
        @PathVariable teamId: UUID,
    ): ResponseEntity<Void> {
        teamService.acceptInvite(userId, teamId)
        return ResponseEntity.noContent().build()
    }

    @PostMapping("/team/{teamId}/deny-invite")
    fun denyInvite(
        @RequestHeader(Headers.USER_ID) userId: UUID,
        @PathVariable teamId: UUID,
    ): ResponseEntity<Void> {
        teamService.denyInvite(userId, teamId)
        return ResponseEntity.noContent().build()
    }

    @GetMapping("/team/{teamId}/members")
    fun getMembers(
        @RequestHeader(Headers.USER_ID) userId: UUID,
        @PathVariable teamId: UUID,
    ): ResponseEntity<List<User>> {
        val members: List<User> = teamService.getMembers(userId, teamId)
        return ResponseEntity.ok(members)
    }

    @GetMapping("/team/{teamId}")
    fun getTeamDetails(
        @RequestHeader(Headers.USER_ID) userId: UUID,
        @PathVariable teamId: UUID,
    ): ResponseEntity<Team> = teamService.retrieveTeam(userId, teamId)?.let { ResponseEntity.ok(it) } ?: ResponseEntity.notFound().build()
}
