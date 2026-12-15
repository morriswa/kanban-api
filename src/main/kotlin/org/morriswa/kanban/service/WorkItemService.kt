package org.morriswa.kanban.service

import io.temporal.client.WorkflowClient
import io.temporal.client.WorkflowOptions
import io.temporal.client.WorkflowStub
import org.morriswa.kanban.model.CreateWorkItemCommand
import org.morriswa.kanban.model.CreateWorkItemRequest
import org.morriswa.kanban.model.UpdateWorkItemCommand
import org.morriswa.kanban.model.WorkItem
import org.morriswa.kanban.model.toWire
import org.morriswa.kanban.repo.WorkItemViewRepo
import org.morriswa.kanban.temporal.workflow.CreateWorkItemWorkflow
import org.morriswa.kanban.temporal.workflow.CreateWorkItemWorkflowImpl.Companion.TASK_QUEUE
import org.morriswa.kanban.temporal.workflow.UpdateWorkItemWorkflow
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class WorkItemService(
    private val workItemViews: WorkItemViewRepo,
    private val workflowClient: WorkflowClient,
) {
    fun get(
        boardId: UUID,
        workItemId: Int,
    ): WorkItem? = workItemViews.getByBoardIdAndWorkItemId(boardId, workItemId)?.toWire()

    fun getAll(boardId: UUID): List<WorkItem> =
        workItemViews
            .getAllByBoardId(boardId)
            .map {
                it.toWire()
            }.sortedByDescending { it.lastUpdated }

    fun create(
        userId: UUID,
        boardId: UUID,
        request: CreateWorkItemRequest,
    ) {
        val workflowId = UUID.randomUUID()
        val workflow =
            workflowClient.newWorkflowStub(
                CreateWorkItemWorkflow::class.java,
                WorkflowOptions
                    .newBuilder()
                    .setTaskQueue(TASK_QUEUE)
                    .setWorkflowId("create-work-item-$workflowId")
                    .build(),
            )
        WorkflowClient.start {
            workflow.run(
                workflowId,
                CreateWorkItemCommand(
                    assignedTo = request.assignedTo,
                    status = request.status ?: "todo",
                    title = request.title,
                    description = request.description,
                    createdBy = userId,
                    boardId = boardId,
                ),
            )
        }
        WorkflowStub.fromTyped(workflow).getResult(Void::class.java)
    }

    fun update(
        boardId: UUID,
        workItemId: Int,
        field: String,
        message: String,
    ) {
        val workflowId = UUID.randomUUID()
        val workflow =
            workflowClient.newWorkflowStub(
                UpdateWorkItemWorkflow::class.java,
                WorkflowOptions
                    .newBuilder()
                    .setTaskQueue(TASK_QUEUE)
                    .setWorkflowId("update-work-item-$workflowId")
                    .build(),
            )
        WorkflowClient.start {
            workflow.run(
                workflowId,
                UpdateWorkItemCommand(
                    boardId = boardId,
                    workItemId = workItemId,
                    field = field,
                    value = message,
                ),
            )
        }
        WorkflowStub.fromTyped(workflow).getResult(Void::class.java)
    }
}
