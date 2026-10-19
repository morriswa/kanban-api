package org.morriswa.kanban.spring.config

import org.morriswa.kanban.exception.BadRequestException
import org.morriswa.kanban.exception.ForbiddenRequestException
import org.morriswa.kanban.exception.ValidationException
import org.morriswa.kanban.model.GenericMessage
import org.slf4j.LoggerFactory
import org.springframework.dao.DataAccessException
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler
import tools.jackson.databind.ObjectMapper

/**
 * provides error handlers for all controllers
 *
 * @author William A. Morris
 * @since 2024-01-19
 */
@ControllerAdvice
class WebErrorHandler(
    private val objectMapper: ObjectMapper,
) {
    private val log = LoggerFactory.getLogger(WebErrorHandler::class.java)

    // Generic Internal Server Error handler
    @ExceptionHandler(Exception::class) // Catch any and all unexpected exceptions thrown in any controller
    fun internalServerError(e: Exception): ResponseEntity<*> {
        log.error("Encountered unexpected (500) error: ", e)

        // and return a 500 with as much relevant information as they deserve
        return ResponseEntity.internalServerError().body(e.message)
    }

    // Generic Data Access Exception handler
    @ExceptionHandler(
        DataAccessException::class,
    ) // Catch any and all unexpected exceptions thrown in any controller
    fun dataAccessExceptionHandler(dae: Exception): ResponseEntity<*> {
        log.error("Encountered unexpected data access exception {}: ", dae.message, dae)

        // and return a 500 with as much relevant information as they deserve
        return ResponseEntity.internalServerError().build<Void>()
    }

    @ExceptionHandler( // catches expected exceptions including...
        BadRequestException::class, // Bad Requests...
        HttpMessageNotReadableException::class,
    )
    fun badRequest(e: Exception): ResponseEntity<*> {
        // and assume user fault [400]
        return ResponseEntity
            .badRequest()
            .contentType(MediaType.APPLICATION_JSON)
            .body(objectMapper.writeValueAsString(GenericMessage(e.message ?: "No message provided")))
    }

    @ExceptionHandler( // catches expected exceptions including...
        ForbiddenRequestException::class, // really Bad Requests...
    )
    fun forbiddenRequest(e: Exception): ResponseEntity<*> {
        // and assume user fault [400]
        return ResponseEntity
            .status(HttpStatus.FORBIDDEN)
            .contentType(MediaType.APPLICATION_JSON)
            .body(objectMapper.writeValueAsString(GenericMessage(e.message ?: "No message provided")))
    }

    @ExceptionHandler(ValidationException::class) // exception handler for expected validation errors
    fun validationErrors(e: Exception): ResponseEntity<*> {
        val ve = e as ValidationException
        // and assume user fault [400]
        return ResponseEntity
            .badRequest()
            .contentType(MediaType.APPLICATION_JSON)
            .body(objectMapper.writeValueAsString(ve.validationErrors))
    }
}
