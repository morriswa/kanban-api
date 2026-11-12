package org.morriswa.kanban.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.IdClass
import jakarta.persistence.Table
import org.hibernate.annotations.Generated
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.generator.EventType
import org.hibernate.type.SqlTypes
import tools.jackson.databind.JsonNode
import java.io.Serializable
import java.time.Instant
import java.util.UUID

// @Entity
// @Table(name = "work_item_event")
// class WorkItemEvent(
//    @Id
//    @Generated(event = [EventType.INSERT])
//    @Column(name = "event_id", nullable = false, updatable = false, insertable = false)
//    var eventId: UUID? = null,
//    @Column(name = "board_id", nullable = false, updatable = false)
//    var boardId: UUID,
//    @Column(name = "work_item_id", nullable = false, updatable = false)
//    var workItemId: Int,
//    @Column(name = "event_type", nullable = false, updatable = false)
//    var eventType: String,
//    @org.hibernate.annotations.Generated(event = [EventType.INSERT])
//    @Column(name = "date_committed", nullable = false, updatable = false, insertable = false)
//    var dateCommitted: Instant? = null,
//    @JdbcTypeCode(SqlTypes.JSON)
//    @Column(nullable = false, updatable = false)
//    var data: JsonNode,
// )

data class WorkItemId(
    val boardId: UUID? = null,
    val workItemId: Int? = null,
) : Serializable

@Entity
@Table(name = "work_item_view")
@IdClass(WorkItemId::class)
class WorkItemView(
    @Id
    @Column(name = "board_id", nullable = false, updatable = false)
    var boardId: UUID,
    @Id
    @Column(name = "work_item_id", nullable = false, updatable = false)
    var workItemId: Int,
    @Column(nullable = false)
    var status: String,
    @Column
    var title: String?,
    @Column
    var description: String?,
    @Column
    var assignedTo: UUID?,
    @Column(nullable = false, updatable = false)
    var dateCreated: Instant,
    @Column(nullable = false, updatable = false)
    var lastUpdated: Instant,
    @Column(nullable = false, updatable = false)
    var createdBy: UUID,
)

@Entity
@Table(name = "next_work_item_id")
class WorkItemIdNextId(
    @Id
    @Column(name = "board_id", nullable = false, updatable = false)
    var boardId: UUID,
    @Column(name = "work_item_id", nullable = false)
    var workItemId: Int,
)
