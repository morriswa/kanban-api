package org.morriswa.kanban.controller

import org.morriswa.core.Headers
import org.morriswa.core.model.User
import org.morriswa.kanban.service.TeamMemberService
import org.morriswa.kanban.service.UserLookupService
import org.morriswa.kanban.teammember.TeamInvite
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
class UserController(
    private val userLookupService: UserLookupService,
    private val teamMemberService: TeamMemberService,
) {
    @GetMapping("/user-search")
    fun searchUsers(
        @RequestParam email: String,
    ): ResponseEntity<List<User>> = ResponseEntity.ok(userLookupService.lookupUsersByEmail(email))

    @GetMapping("/invites")
    fun getUserInvites(
        @RequestHeader(Headers.USER_ID) userId: UUID,
    ): ResponseEntity<List<TeamInvite>> = ResponseEntity.ok(teamMemberService.getAllInvites(userId))
}
