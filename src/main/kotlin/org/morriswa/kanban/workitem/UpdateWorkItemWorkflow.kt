package org.morriswa.kanban.workitem

import io.temporal.activity.ActivityOptions
import io.temporal.spring.boot.WorkflowImpl
import io.temporal.workflow.Workflow
import io.temporal.workflow.WorkflowInterface
import io.temporal.workflow.WorkflowMethod
import org.morriswa.kanban.exception.BadRequestException
import org.morriswa.kanban.model.UpdateWorkItemCommand
import org.morriswa.kanban.model.UpdateWorkItemEvent
import org.morriswa.kanban.workitem.CreateWorkItemWorkflowImpl.Companion.TASK_QUEUE
import java.time.Duration
import java.util.UUID

@WorkflowInterface
interface UpdateWorkItemWorkflow {
    @WorkflowMethod
    fun run(
        id: UUID,
        command: UpdateWorkItemCommand,
    )
}

@WorkflowImpl(taskQueues = [TASK_QUEUE])
class UpdateWorkItemWorkflowImpl : UpdateWorkItemWorkflow {
    private val log = Workflow.getLogger(javaClass)

    var workflowState = "CREATED"

    private val activities =
        Workflow.newActivityStub(
            WorkItemActivities::class.java,
            ActivityOptions
                .newBuilder()
                .setTaskQueue(TASK_QUEUE)
                .setScheduleToCloseTimeout(Duration.ofSeconds(60))
                .build(),
        )

    override fun run(
        id: UUID,
        command: UpdateWorkItemCommand,
    ) {
        val stateId =
            activities.getStateId(WorkItemId(command.boardId, command.workItemId)) ?: throw BadRequestException("Failed to locate state")
        val event =
            UpdateWorkItemEvent(
                clearFields = command.clearFields,
                field = command.field,
                value = command.value,
            )
        activities.commitUpdateWorkItemEvent(
            stateId,
            event,
        )

        log.info("Workflow $id is completing successfully")
        workflowState = "COMPLETED_SUCCESSFULLY"

        Workflow.await { workflowState.startsWith("COMPLETED") }
    }
}
