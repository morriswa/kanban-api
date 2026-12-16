package org.morriswa.kanban.teammember

import java.time.Instant
import java.util.UUID

data class InviteTeamMemberCommand(
    val userId: UUID,
    val teamId: UUID,
    val newMemberEmail: String,
    val message: String? = null,
)

class InviteTeamMemberEvent(
    val initiatingUserId: UUID,
    val inviteeUserId: UUID,
    val teamId: UUID,
    val message: String? = null,
)

class AcceptInviteEvent

class TeamMember(
    val teamId: UUID,
    val userId: UUID,
    var role: String,
    var status: String,
    var dateJoined: Instant? = null,
    var dateInvited: Instant,
    val invitedBy: UUID,
)
