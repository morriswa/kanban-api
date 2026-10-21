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
@Table(name = "team")
class Team(
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", insertable = false)
    var teamId: UUID? = null,
    @Column(name = "user_id", nullable = false)
    var userId: UUID,
    @Column(name = "name", unique = true, nullable = false)
    var teamName: String,
    @Column(name = "date_created", nullable = false, insertable = false, updatable = false)
    var dateCreated: Instant? = null,
)
