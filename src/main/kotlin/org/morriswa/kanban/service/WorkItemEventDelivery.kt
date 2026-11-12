package org.morriswa.kanban.service

import jakarta.transaction.Transactional
import org.morriswa.kanban.dao.WorkItemEventRepo
import org.morriswa.kanban.entity.WorkItemEvent
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@Service
class WorkItemEventDelivery(
    private val workItemEvents: WorkItemEventRepo,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    @Transactional
    fun deliver(event: WorkItemEvent): WorkItemEvent {
        if (event.eventType == "TICKET_CREATED") {
            val workItemId: Int = workItemEvents.nextWorkItemIdForBoard(event.boardId)
            event.workItemId = workItemId
        }

        val persistedEvent =
            workItemEvents.save(
                event,
            )
        log.info("Committed {} event", persistedEvent.eventType)
        return persistedEvent
    }
}
