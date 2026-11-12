package org.morriswa.kanban.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.hibernate.annotations.Generated
import org.hibernate.generator.EventType
import java.util.UUID

@Entity
@Table(name = "work_item_state")
class WorkItemStateEntity(
    @Id
    @Generated(event = [EventType.INSERT])
    @Column(name = "state_id", nullable = false, updatable = false, insertable = false)
    var stateId: UUID? = null,
    @Column(name = "board_id", nullable = false, updatable = false)
    var boardId: UUID,
    @Column(name = "work_item_id", nullable = false, updatable = false)
    var workItemId: Int,
)
