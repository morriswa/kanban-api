package org.morriswa.kanban.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.IdClass
import jakarta.persistence.Table
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import org.morriswa.kanban.model.EventPayload
import java.io.Serializable
import java.time.Instant
import java.util.UUID

data class WorkItemEventId(
    val boardId: UUID,
    val workItemId: Int,
    val eventId: Int,
) : Serializable

@Entity
@Table(name = "work_item_event")
@IdClass(WorkItemEventId::class)
class WorkItemEvent(
    @Id
    @Column(name = "board_id", nullable = false, updatable = false)
    var boardId: UUID,
    @Id
    @Column(name = "work_item_id", nullable = false, updatable = false)
    var workItemId: Int,
    @Id
    @Column(name = "event_id", nullable = false, updatable = false)
    var eventId: Int,
    @Column(name = "event_type", nullable = false, updatable = false)
    var eventType: String,
    @Column(name = "date_committed", nullable = false, updatable = false, insertable = false)
    var dateCommitted: Instant? = null,
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, updatable = false)
    var data: EventPayload,
)
