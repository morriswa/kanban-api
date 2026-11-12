package org.morriswa.kanban.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.util.UUID

@Entity
@Table(name = "work_item")
class WorkItemEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false)
    var id: UUID? = null,
    @Column(name = "board_id", nullable = false)
    var boardId: UUID,
    @Column(name = "work_item_id", nullable = false, unique = true, updatable = false)
    var workItemId: Long,
    @Column(name = "assigned_to")
    var assignedTo: UUID? = null,
    @Column(nullable = false)
    var status: String = "todo",
    @Column(name = "title", nullable = false)
    var title: String,
    @Column
    var description: String? = null,
)
