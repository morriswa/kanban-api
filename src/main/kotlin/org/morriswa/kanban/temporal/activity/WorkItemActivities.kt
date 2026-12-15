package org.morriswa.kanban.temporal.activity

import io.temporal.activity.ActivityInterface
import io.temporal.activity.ActivityMethod
import io.temporal.spring.boot.ActivityImpl
import org.morriswa.eventsourcing.service.EventDelivery
import org.morriswa.eventsourcing.service.EventLookupService
import org.morriswa.kanban.model.CreateWorkItemEvent
import org.morriswa.kanban.model.UpdateWorkItemEvent
import org.morriswa.kanban.repo.WorkItemStateMapRepo
import org.morriswa.kanban.repo.WorkItemViewRepo
import org.morriswa.kanban.temporal.workflow.CreateWorkItemWorkflowImpl
import org.morriswa.kanban.workitem.WorkItemId
import org.morriswa.kanban.workitem.WorkItemIdService
import org.morriswa.kanban.workitem.WorkItemState
import org.morriswa.kanban.workitem.WorkItemStateMap
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import tools.jackson.databind.ObjectMapper
import java.util.UUID

@ActivityInterface
interface WorkItemActivities {
    @ActivityMethod
    fun getWorkItemId(boardId: UUID): Int

    @ActivityMethod
    fun getStateId(id: WorkItemId): UUID?

    @ActivityMethod
    fun getState(stateId: UUID): WorkItemState?

    @ActivityMethod
    fun commitCreateWorkItemEvent(
        stateId: UUID,
        event: CreateWorkItemEvent,
    )

    @ActivityMethod
    fun commitUpdateWorkItemEvent(
        stateId: UUID,
        event: UpdateWorkItemEvent,
    )
}

@Component
@ActivityImpl(taskQueues = [CreateWorkItemWorkflowImpl.TASK_QUEUE])
class WorkItemActivitiesImpl(
    private val workItemViews: WorkItemViewRepo,
    private val workItemStateMap: WorkItemStateMapRepo,
    private val eventStream: EventDelivery,
    private val eventLookup: EventLookupService,
    private val workItemIds: WorkItemIdService,
    private val objectMapper: ObjectMapper,
) : WorkItemActivities {
    private val log = LoggerFactory.getLogger(WorkItemActivities::class.java)

    override fun getWorkItemId(boardId: UUID): Int = workItemIds.next(boardId)

    override fun getStateId(id: WorkItemId): UUID =
        workItemStateMap.getByBoardIdAndWorkItemId(id.boardId, id.workItemId)?.stateId
            ?: run {
                workItemStateMap.save(WorkItemStateMap(boardId = id.boardId, workItemId = id.workItemId))
                return requireNotNull(workItemStateMap.getByBoardIdAndWorkItemId(id.boardId, id.workItemId)?.stateId)
            }

    override fun getState(stateId: UUID): WorkItemState? {
        val workItemEvents =
            eventLookup.getEventLedger("WorkItem", stateId)
        if (workItemEvents.isEmpty()) {
            return null
        }
        return WorkItemState(
            objectMapper,
            workItemEvents.toMutableList(),
        )
    }

    override fun commitCreateWorkItemEvent(
        stateId: UUID,
        event: CreateWorkItemEvent,
    ) {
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
        stateId: UUID,
        event: UpdateWorkItemEvent,
    ) {
        eventStream.deliver("WorkItem", "TICKET_UPDATED", stateId, event)
        val events = eventLookup.getEventLedger("WorkItem", stateId)
        val updatedItemView = WorkItemState(objectMapper, events).toView()

        workItemViews.save(updatedItemView)
        log.info("Hydrated WorkItemView for workItem: {} on board: {}", updatedItemView.workItemId, updatedItemView.boardId)
    }
}
