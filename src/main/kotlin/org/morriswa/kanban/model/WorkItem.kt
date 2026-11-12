package org.morriswa.kanban.model

import org.morriswa.kanban.entity.WorkItemView
import org.morriswa.kanban.events.model.Event
import java.time.Instant
import java.util.UUID

data class CreateWorkItemCommand(
    var assignedTo: UUID? = null,
    var status: String = "todo",
    var title: String? = null,
    var description: String? = null,
    var createdBy: UUID,
    val boardId: UUID,
)

data class CreateWorkItemEvent(
    val workItemId: Int,
    val boardId: UUID,
    var assignedTo: UUID? = null,
    var status: String = "todo",
    var title: String? = null,
    var description: String? = null,
    var createdBy: UUID,
) : Event

data class UpdateWorkItemCommand(
    var boardId: UUID,
    var workItemId: Int,
    var clearFields: List<String> = listOf(),
    var field: String? = null,
    var value: Any? = null,
)

data class UpdateWorkItemEvent(
    var clearFields: List<String> = listOf(),
    var field: String? = null,
    var value: Any? = null,
) : Event

data class WorkItemWire(
    val id: UUID? = null,
    val boardId: UUID? = null,
    val workItemId: String? = null,
    val status: String? = "todo",
    val title: String,
    val description: String? = null,
    val assignedTo: UUID? = null,
)

data class WorkItem(
    val boardId: UUID,
    val workItemId: Int,
    var status: String,
    var title: String? = null,
    var description: String? = null,
    var assignedTo: UUID? = null,
    val dateCreated: Instant,
    val createdBy: UUID,
    var lastUpdated: Instant,
)

fun WorkItemView.toWire(): WorkItem =
    WorkItem(
        boardId = boardId,
        workItemId = workItemId,
        status = status,
        title = title,
        description = description,
        assignedTo = assignedTo,
        dateCreated = dateCreated,
        createdBy = createdBy,
        lastUpdated = lastUpdated,
    )

fun WorkItem.toView(): WorkItemView =
    WorkItemView(
        boardId = boardId,
        workItemId = workItemId,
        status = status,
        title = title,
        description = description,
        assignedTo = assignedTo,
        dateCreated = dateCreated,
        createdBy = createdBy,
        lastUpdated = lastUpdated,
    )
