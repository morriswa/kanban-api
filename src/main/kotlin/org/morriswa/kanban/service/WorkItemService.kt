package org.morriswa.kanban.service

import io.temporal.client.WorkflowClient
import io.temporal.client.WorkflowOptions
import io.temporal.client.WorkflowStub
import org.morriswa.kanban.config.TemporalTaskQueues.Companion.WORK_ITEM_TASK_QUEUE
import org.morriswa.kanban.workitem.CreateWorkItemCommand
import org.morriswa.kanban.workitem.CreateWorkItemRequest
import org.morriswa.kanban.workitem.CreateWorkItemWorkflow
import org.morriswa.kanban.workitem.UpdateWorkItemCommand
import org.morriswa.kanban.workitem.UpdateWorkItemWorkflow
import org.morriswa.kanban.workitem.WorkItem
import org.morriswa.kanban.workitem.WorkItemViewRepo
import org.morriswa.kanban.workitem.toWire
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
                    .setTaskQueue(WORK_ITEM_TASK_QUEUE)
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
                    .setTaskQueue(WORK_ITEM_TASK_QUEUE)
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
