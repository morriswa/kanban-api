package org.morriswa.kanban.teammember

import java.time.Instant
import java.util.UUID

data class InviteTeamMemberCommand(
    val userId: UUID,
    val teamId: UUID,
    val inviteId: UUID,
    val inviteeUserId: UUID,
    val message: String? = null,
)

data class InviteTeamMemberEvent(
    val initiatingUserId: UUID,
    val inviteeUserId: UUID,
    val inviteId: UUID,
    val teamId: UUID,
    val message: String? = null,
)

data class TeamMember(
    val teamId: UUID,
    val userId: UUID,
    var role: String,
    var status: String,
    var dateJoined: Instant? = null,
    var dateInvited: Instant,
    val invitedBy: UUID,
    val inviteId: UUID,
)

data class TeamInvite(
    val inviteId: UUID,
    val teamId: UUID,
    val teamName: String,
    val dateInvited: Instant,
    val invitedBy: UUID,
    val invitedByEmail: String,
)
