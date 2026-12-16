package org.morriswa.kanban.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.IdClass
import jakarta.persistence.Table
import java.io.Serializable
import java.time.Instant
import java.util.UUID

data class TeamRosterId(
    var teamId: UUID,
    var userId: UUID,
) : Serializable {
    fun toDomainEventStateId(): String = "$teamId-$userId"
}

@Entity
@Table(name = "team_roster")
@IdClass(TeamRosterId::class)
class TeamRoster(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "team_id", insertable = false)
    var teamId: UUID? = null,
    @Id
    @Column(name = "user_id", nullable = false)
    var userId: UUID,
    @Column(name = "date_created", nullable = false, insertable = false, updatable = false)
    var dateCreated: Instant? = null,
)
