package org.morriswa.kanban.controller

import org.morriswa.kanban.model.GenericMessage
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

/**
 * exposes http endpoints so that admins and devs can have some utility functionality
 * @author morriswa
 */
@RestController
class UtilityController {
    @GetMapping("/actuator/health")
    fun healthEndpoint(): ResponseEntity<*> {
        return ResponseEntity.ok(GenericMessage("Hello world!"))
    }
}
