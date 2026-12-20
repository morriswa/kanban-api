package org.morriswa.kanban.workitem

import io.temporal.activity.ActivityInterface
import io.temporal.activity.ActivityMethod
import io.temporal.spring.boot.ActivityImpl
import org.morriswa.core.exception.BadRequestException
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
    fun commitCreateWorkItemEvent(event: CreateWorkItemEvent)

    @ActivityMethod
    fun commitUpdateWorkItemEvent(event: UpdateWorkItemEvent)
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

    private fun getWorkItemId(boardId: UUID): Int = workItemViews.getNextWorkItemIdForBoard(boardId) ?: 1

    override fun commitCreateWorkItemEvent(event: CreateWorkItemEvent) {
        val workItemId = getWorkItemId(event.boardId)
        val state = workItemViews.getByBoardIdAndWorkItemId(event.boardId, workItemId)
        if (state != null) {
            throw BadRequestException("bruh this work item already exists")
        }
        val stateId = WorkItemId(event.boardId, workItemId).toDomainEventStateId()
        val domainEvent = eventStream.deliver("WorkItem", "TICKET_CREATED", stateId, event)
        val newItemView =
            WorkItemView(
                boardId = event.boardId,
                workItemId = workItemId,
                status = event.status,
                title = event.title,
                description = event.description,
                assignedTo = event.assignedTo,
                dateCreated = requireNotNull(domainEvent.dateCommitted),
                createdBy = event.createdBy,
                lastUpdated = requireNotNull(domainEvent.dateCommitted),
            )
        workItemViews.save(newItemView)
        log.info("Created workItem: {} on board: {}", newItemView.workItemId, newItemView.boardId)
    }

    override fun commitUpdateWorkItemEvent(event: UpdateWorkItemEvent) {
        val stateId = WorkItemId(event.boardId, event.workItemId).toDomainEventStateId()
        val domainEvent = eventStream.deliver("WorkItem", "TICKET_UPDATED", stateId, event)
        val itemView =
            workItemViews.getByBoardIdAndWorkItemId(event.boardId, event.workItemId)
                ?: throw BadRequestException("bruh this work item doesnt exist")
        itemView.lastUpdated = requireNotNull(domainEvent.dateCommitted)
        if (event.clearFields.isNotEmpty()) {
            event.clearFields.forEach { fieldToClear ->
                when (fieldToClear) {
                    "assignedTo" -> {
                        itemView.assignedTo = null
                    }

                    "title" -> {
                        itemView.title = null
                    }

                    "description" -> {
                        itemView.description = null
                    }
                }
            }
        } else if (event.field != null) {
            when (event.field) {
                "status" -> {
                    itemView.status = event.value as String
                }

                "assignedTo" -> {
                    itemView.assignedTo = UUID.fromString(event.value as String)
                }

                "title" -> {
                    itemView.title = event.value as String
                }

                "description" -> {
                    itemView.description = event.value as String?
                }
            }
        } else {
            throw BadRequestException("we dont know what you want")
        }
        workItemViews.save(itemView)
        log.info("Updated workItem: {} on board: {}", itemView.workItemId, itemView.boardId)
    }
}
