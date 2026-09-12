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
    @Column(name = "id", nullable = false)
    var boardId : UUID? = null,

    @Column(name = "user_id", nullable = false)
    var userId : UUID,

    @Column(nullable = false)
    var name : String,

    @Column(name = "date_created", nullable = false, insertable = false)
    var dateCreated : Instant? = null,
);
