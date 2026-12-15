package org.morriswa.kanban.temporal.workflow

import io.temporal.activity.ActivityOptions
import io.temporal.spring.boot.WorkflowImpl
import io.temporal.workflow.Workflow
import io.temporal.workflow.WorkflowInterface
import io.temporal.workflow.WorkflowMethod
import org.morriswa.kanban.exception.BadRequestException
import org.morriswa.kanban.model.CreateWorkItemCommand
import org.morriswa.kanban.model.CreateWorkItemEvent
import org.morriswa.kanban.temporal.activity.WorkItemActivities
import org.morriswa.kanban.workitem.WorkItemId
import java.time.Duration
import java.util.UUID

@WorkflowInterface
interface CreateWorkItemWorkflow {
    @WorkflowMethod
    fun run(
        id: UUID,
        command: CreateWorkItemCommand,
    )
}

@WorkflowImpl(taskQueues = [CreateWorkItemWorkflowImpl.TASK_QUEUE])
class CreateWorkItemWorkflowImpl : CreateWorkItemWorkflow {
    companion object {
        const val TASK_QUEUE = "WorkItemTq"
    }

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
        command: CreateWorkItemCommand,
    ) {
        requireNotNull(command.boardId)
        requireNotNull(command.status)
        requireNotNull(command.createdBy)

        log.info("Workflow $id started, received CreateWorkItemCommand on board ${command.boardId}")
        workflowState = "RUNNING"
        val workItemId = activities.getWorkItemId(command.boardId)
        val stateId = activities.getStateId(WorkItemId(command.boardId, workItemId)) ?: throw BadRequestException("bye bye")
        log.info("Workflow $id successfully located work item state $stateId")
        val state = activities.getState(stateId)
        if (state != null) {
            throw BadRequestException("bruh this work item already exists")
        }
        val event =
            CreateWorkItemEvent(
                boardId = command.boardId,
                workItemId = workItemId,
                assignedTo = command.assignedTo,
                status = command.status as String,
                title = command.title,
                description = command.description,
                createdBy = command.createdBy as UUID,
            )
        log.info("Workflow $id is delivering TICKET_CREATED event")
        activities.commitCreateWorkItemEvent(
            "TICKET_CREATED",
            stateId,
            event,
        )
        log.info("Workflow $id is completing successfully")
        workflowState = "COMPLETED_SUCCESSFULLY"

        Workflow.await { workflowState.startsWith("COMPLETED") }
    }
}
