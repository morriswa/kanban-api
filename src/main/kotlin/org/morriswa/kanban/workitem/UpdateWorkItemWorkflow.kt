package org.morriswa.kanban.workitem

import io.temporal.activity.ActivityOptions
import io.temporal.spring.boot.WorkflowImpl
import io.temporal.workflow.Workflow
import io.temporal.workflow.WorkflowInterface
import io.temporal.workflow.WorkflowMethod
import org.morriswa.kanban.config.TemporalTaskQueues.Companion.WORK_ITEM_TASK_QUEUE
import java.time.Duration

@WorkflowInterface
interface UpdateWorkItemWorkflow {
    @WorkflowMethod
    fun run(event: UpdateWorkItemEvent)
}

@WorkflowImpl(taskQueues = [WORK_ITEM_TASK_QUEUE])
class UpdateWorkItemWorkflowImpl : UpdateWorkItemWorkflow {
    private val log = Workflow.getLogger(javaClass)

    var workflowState = "CREATED"

    private val activities =
        Workflow.newActivityStub(
            WorkItemActivities::class.java,
            ActivityOptions
                .newBuilder()
                .setTaskQueue(WORK_ITEM_TASK_QUEUE)
                .setScheduleToCloseTimeout(Duration.ofSeconds(60))
                .build(),
        )

    override fun run(event: UpdateWorkItemEvent) {
        activities.commitUpdateWorkItemEvent(
            event,
        )
    }
}
