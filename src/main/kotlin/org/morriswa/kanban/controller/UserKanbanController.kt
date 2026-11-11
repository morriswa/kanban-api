package org.morriswa.kanban.controller

import org.morriswa.kanban.service.KanbanService
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RequestMapping("/user")
@RestController
class UserKanbanController(
    private val service: KanbanService,
)
