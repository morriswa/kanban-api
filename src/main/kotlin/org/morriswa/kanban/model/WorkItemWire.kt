package org.morriswa.kanban.model

import java.util.UUID

data class WorkItemWire(
    val id: UUID? = null,
    val boardId: UUID,
    val workItemId: String? = null,
    val status: String = "todo",
    val title: String,
    val description: String? = null,
)
