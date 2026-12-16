package org.morriswa.kanban.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.IdClass
import jakarta.persistence.Table
import java.io.Serializable
import java.time.Instant
import java.util.UUID

data class TeamMemberId(
    var teamId: UUID,
    var userId: UUID,
) : Serializable {
    fun toDomainEventStateId(): String = "$teamId-$userId"
}

@Table(name = "team_member_view")
@Entity
@IdClass(TeamMemberId::class)
class TeamMemberView(
    @Id
    @Column(name = "team_id", nullable = false)
    var teamId: UUID? = null,
    @Id
    @Column(name = "user_id", nullable = false)
    var userId: UUID,
    @Column(name = "date_invited", nullable = false)
    var dateInvited: Instant? = null,
    @Column(name = "invited_by", nullable = false)
    var invitedBy: UUID? = null,
    @Column(name = "role", nullable = false)
    var role: String,
    @Column(name = "status", nullable = false)
    var status: String,
    @Column(name = "date_joined")
    var dateJoined: Instant? = null,
)
