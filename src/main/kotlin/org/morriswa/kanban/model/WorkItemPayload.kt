package org.morriswa.kanban.model

import tools.jackson.databind.annotation.JsonSerialize
import java.util.UUID

@JsonSerialize
data class WorkItemPayload(
    var id: UUID,
    var boardId: UUID,
    var workItemId: Long,
    var assignedTo: UUID? = null,
    var status: String = "todo",
    var title: String,
    var description: String? = null,
    var clearFields: List<String>,
)
