package org.morriswa.kanban.workitem

import io.temporal.activity.ActivityInterface
import io.temporal.activity.ActivityMethod
import io.temporal.spring.boot.ActivityImpl
import org.morriswa.eventsourcing.service.EventDelivery
import org.morriswa.eventsourcing.service.EventLookupService
import org.morriswa.kanban.config.TemporalTaskQueues.Companion.WORK_ITEM_TASK_QUEUE
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import tools.jackson.databind.ObjectMapper
import java.util.UUID

@ActivityInterface
interface WorkItemActivities {
    @ActivityMethod
    fun getWorkItemId(boardId: UUID): Int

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
@ActivityImpl(taskQueues = [WORK_ITEM_TASK_QUEUE])
class WorkItemActivitiesImpl(
    private val workItemViews: WorkItemViewRepo,
    private val eventStream: EventDelivery,
    private val eventLookup: EventLookupService,
    private val objectMapper: ObjectMapper,
) : WorkItemActivities {
    private val log = LoggerFactory.getLogger(WorkItemActivities::class.java)

    override fun getWorkItemId(boardId: UUID): Int = workItemViews.getNextWorkItemIdForBoard(boardId) ?: 1

    override fun getWorkItemState(
        boardId: UUID,
        workItemId: Int,
    ): WorkItemState? {
        val workItemEvents =
            eventLookup.getEventLedger("WorkItem", WorkItemId(boardId, workItemId).toDomainEventStateId())
        if (workItemEvents.isEmpty()) {
            return null
        }
        return WorkItemState(
            objectMapper,
            workItemEvents.toMutableList(),
        )
    }

    override fun commitCreateWorkItemEvent(event: CreateWorkItemEvent) {
        val stateId = WorkItemId(event.boardId, event.workItemId).toDomainEventStateId()
        eventStream.deliver("WorkItem", "TICKET_CREATED", stateId, event)
        val events = eventLookup.getEventLedger("WorkItem", stateId)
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
        val stateId = WorkItemId(boardId, workItemId).toDomainEventStateId()
        eventStream.deliver("WorkItem", "TICKET_UPDATED", stateId, event)
        val events = eventLookup.getEventLedger("WorkItem", stateId)
        val updatedItemView = WorkItemState(objectMapper, events).toView()

        workItemViews.save(updatedItemView)
        log.info("Hydrated WorkItemView for workItem: {} on board: {}", updatedItemView.workItemId, updatedItemView.boardId)
    }
}
