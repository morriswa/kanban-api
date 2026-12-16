package org.morriswa.kanban.workitem

import io.temporal.activity.ActivityInterface
import io.temporal.activity.ActivityMethod
import io.temporal.spring.boot.ActivityImpl
import org.morriswa.eventsourcing.service.EventDelivery
import org.morriswa.eventsourcing.service.EventLookupService
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import tools.jackson.databind.ObjectMapper
import java.util.UUID

@ActivityInterface
interface WorkItemActivities {
    @ActivityMethod
    fun getWorkItemId(boardId: UUID): Int

    @ActivityMethod
    fun getStateId(id: WorkItemId): String?

    @ActivityMethod
    fun getWorkItemState(
        boardId: UUID,
        workItemId: Int,
    ): WorkItemState?

    @ActivityMethod
    fun commitCreateWorkItemEvent(event: CreateWorkItemEvent)

    @ActivityMethod
    fun commitUpdateWorkItemEvent(
        boardId: UUID,
        workItemId: Int,
        event: UpdateWorkItemEvent,
    )
}

@Component
@ActivityImpl(taskQueues = [CreateWorkItemWorkflowImpl.TASK_QUEUE])
class WorkItemActivitiesImpl(
    private val workItemViews: WorkItemViewRepo,
    private val eventStream: EventDelivery,
    private val eventLookup: EventLookupService,
    private val objectMapper: ObjectMapper,
) : WorkItemActivities {
    private val log = LoggerFactory.getLogger(WorkItemActivities::class.java)

    override fun getWorkItemId(boardId: UUID): Int = workItemViews.getNextWorkItemIdForBoard(boardId) ?: 1

    override fun getStateId(id: WorkItemId): String? = workItemViews.getByBoardIdAndWorkItemId(id.boardId, id.workItemId)?.stateId

    override fun getWorkItemState(
        boardId: UUID,
        workItemId: Int,
    ): WorkItemState? {
        val workItemEvents =
            eventLookup.getEventLedger("WorkItem", "$boardId-$workItemId")
        if (workItemEvents.isEmpty()) {
            return null
        }
        return WorkItemState(
            objectMapper,
            workItemEvents.toMutableList(),
        )
    }

    override fun commitCreateWorkItemEvent(event: CreateWorkItemEvent) {
        eventStream.deliver("WorkItem", "TICKET_CREATED", "${event.boardId}-${event.workItemId}", event)
        val events = eventLookup.getEventLedger("WorkItem", "${event.boardId}-${event.workItemId}")
        val newItemView =
            WorkItemState(
                objectMapper,
                events,
            ).toView()
        workItemViews.save(newItemView)
        log.info("Hydrated WorkItemView for workItem: {} on board: {}", newItemView.workItemId, newItemView.boardId)
    }

    override fun commitUpdateWorkItemEvent(
        boardId: UUID,
        workItemId: Int,
        event: UpdateWorkItemEvent,
    ) {
        eventStream.deliver("WorkItem", "TICKET_UPDATED", "$boardId-$workItemId", event)
        val events = eventLookup.getEventLedger("WorkItem", "$boardId-$workItemId")
        val updatedItemView = WorkItemState(objectMapper, events).toView()

        workItemViews.save(updatedItemView)
        log.info("Hydrated WorkItemView for workItem: {} on board: {}", updatedItemView.workItemId, updatedItemView.boardId)
    }
}
