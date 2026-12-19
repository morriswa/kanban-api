package org.morriswa.kanban.controller

import org.morriswa.core.model.User
import org.morriswa.kanban.service.UserLookupService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
class UserController(
    private val userLookupService: UserLookupService,
) {
    @GetMapping("/user-search")
    fun searchUsers(
        @RequestParam email: String,
    ): ResponseEntity<List<User>> = ResponseEntity.ok(userLookupService.lookupUsersByEmail(email))
}
