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
    var teamId: UUID? = null,
    var userId: UUID? = null,
) : Serializable {
    fun toDomainEventStateId(): String {
        require(teamId != null) { "teamId must not be null" }
        require(userId != null) { "userId must not be null" }
        return "$teamId-$userId"
    }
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
    @Column(name = "invite_id", nullable = false)
    var inviteId: UUID,
    @Column(name = "date_invited", nullable = false)
    var dateInvited: Instant,
    @Column(name = "invited_by", nullable = false)
    var invitedBy: UUID,
    @Column(name = "role", nullable = false)
    var role: String,
    @Column(name = "status", nullable = false)
    var status: String,
    @Column(name = "date_joined")
    var dateJoined: Instant? = null,
)
