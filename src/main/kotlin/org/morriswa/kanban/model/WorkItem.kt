package org.morriswa.kanban.model

import tools.jackson.databind.annotation.JsonDeserialize
import tools.jackson.databind.annotation.JsonSerialize
import java.time.Instant
import java.util.UUID

data class CreateWorkItemPayload(
    var assignedTo: UUID? = null,
    var status: String = "todo",
    var title: String? = null,
    var description: String? = null,
    var createdBy: UUID,
)

data class UpdateWorkItemPayload(
    var clearFields: List<String> = listOf(),
    var field: String? = null,
    var value: Any? = null,
)

data class WorkItemWire(
    val id: UUID? = null,
    val boardId: UUID? = null,
    val workItemId: String? = null,
    val status: String? = "todo",
    val title: String,
    val description: String? = null,
    val assignedTo: UUID? = null,
)

data class WorkItemAggSum(
    val boardId: UUID,
    val workItemId: Int,
    var status: String,
    var title: String? = null,
    var description: String? = null,
    var assignedTo: UUID? = null,
    val dateCreated: Instant? = null,
    val createdBy: UUID,
    var lastUpdated: Instant? = null,
)
