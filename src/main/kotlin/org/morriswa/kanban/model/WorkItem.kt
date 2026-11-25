package org.morriswa.kanban.model

import org.morriswa.eventsourcing.model.Event
import org.morriswa.kanban.entity.WorkItemView
import java.time.Instant
import java.util.UUID

data class CreateWorkItemRequest(
    var assignedTo: UUID?,
    var status: String?,
    var title: String?,
    var description: String?,
)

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
