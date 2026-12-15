package org.morriswa.kanban.workitem

import jakarta.persistence.Column
import jakarta.persistence.Embeddable
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.IdClass
import jakarta.persistence.Table
import jakarta.persistence.Version
import org.hibernate.annotations.Generated
import org.hibernate.generator.EventType
import java.io.Serializable
import java.time.Instant
import java.util.UUID

@Embeddable
data class WorkItemId(
    var boardId: UUID,
    var workItemId: Int,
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
    var createdBy: UUID,
    @Column(nullable = false)
    var lastUpdated: Instant,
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

@Entity
@Table(name = "work_item_state")
class WorkItemStateMap(
    @Id
    @Generated(event = [EventType.INSERT])
    @Column(name = "state_id", nullable = false, updatable = false, insertable = false)
    var stateId: UUID? = null,
    @Column(name = "board_id", nullable = false, updatable = false)
    var boardId: UUID,
    @Column(name = "work_item_id", nullable = false, updatable = false)
    var workItemId: Int,
    @Version
    var version: Instant? = null,
)
