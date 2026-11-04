package org.morriswa.kanban.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "kanban_board")
class KanbanBoard(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, insertable = false, updatable = false)
    var boardId: UUID? = null,
    @Column(name = "user_id")
    var userId: UUID? = null,
    @Column(name = "team_id")
    var teamId: UUID? = null,
    @Column(nullable = false)
    var name: String,
    @Column(name = "date_created", nullable = false, insertable = false)
    var dateCreated: Instant? = null,
    @Column(name = "work_item_prefix")
    var workItemPrefix: String? = null,
)
