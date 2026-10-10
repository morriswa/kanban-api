package org.morriswa.kanban.exception

/**
 * Creates an individual Validation Error to be thrown as part of Validation Exception
 *
 * @param field name of the request field that failed validation
 * @param required whether the field being validated is required or optional
 * @param rejectedValue value passed in request
 * @param message error message to be provided
 */
data class ValidationError(
    val field: String,
    val required: Boolean,
    val rejectedValue: String?,
    val message: String,
)

/**
 * AUTHOR: William A. Morris <br></br>
 * CREATION_DATE: 2024-01-23 <br></br>
 * PURPOSE: <br></br>
 *  Exception to throw when the server cannot complete a request due to user input error
 */
class ValidationException : Exception {
    val validationErrors: MutableList<ValidationError?>

    /**
     * Creates a Validation Exception when only one error needs to be returned
     *
     * @param problemField name of the request field that failed validation
     * @param required whether the field being validated is required or optional
     * @param problemValue value passed in request
     * @param errorMessage error message to be provided
     */
    constructor(problemField: String, required: Boolean, problemValue: String, errorMessage: String) : super() {
        this.validationErrors =
            mutableListOf(
                ValidationError(
                    problemField,
                    required,
                    problemValue,
                    errorMessage,
                ),
            )
    }

    /**
     * Creates a Validation Exception when multiple errors need to be returned
     *
     * @param validationErrors to be included in response
     */
    constructor(validationErrors: MutableList<ValidationError?>) : super() {
        this.validationErrors = validationErrors
    }

    /**
     * Creates a blank Validation Exception that users can build upon
     */
    constructor() : super() {
        this.validationErrors = ArrayList()
    }

    /**
     * Adds an error to an existing validation exception
     *
     * @param problemField name of the request field that failed validation
     * @param required whether the field being validated is required or optional
     * @param problemValue value passed in request
     * @param errorMessage error message to be provided
     */
    fun addValidationError(
        problemField: String,
        required: Boolean,
        problemValue: String?,
        errorMessage: String,
    ) {
        this.validationErrors.add(ValidationError(problemField, required, problemValue, errorMessage))
    }

    fun containsErrors(): Boolean = !this.validationErrors.isEmpty()
}
