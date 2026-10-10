package org.morriswa.kanban.exception

/**
 * Generic Exception to throw when the server cannot complete a request for an expected reason
 */
class ForbiddenRequestException(
    msg: String,
) : Exception(msg)
