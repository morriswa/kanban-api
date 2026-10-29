package org.morriswa.kanban.service

import org.morriswa.kanban.dao.KanbanBoardRepo
import org.morriswa.kanban.dao.TeamRepo
import org.morriswa.kanban.dao.TeamRosterRepo
import org.morriswa.kanban.dao.WorkItemRepo
import org.morriswa.kanban.entity.KanbanBoard
import org.morriswa.kanban.entity.Team
import org.morriswa.kanban.entity.TeamRoster
import org.morriswa.kanban.entity.WorkItem
import org.morriswa.kanban.exception.BadRequestException
import org.morriswa.kanban.exception.ForbiddenRequestException
import org.morriswa.kanban.model.TeamWire
import org.morriswa.kanban.model.User
import org.morriswa.kanban.model.WorkItemWire
import org.morriswa.kanban.proxy.UserProxy
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class TeamService(
    private val teams: TeamRepo,
    private val teamRoster: TeamRosterRepo,
    private val boards: KanbanBoardRepo,
    private val workItems: WorkItemRepo,
    private val userProxy: UserProxy,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    fun createTeam(
        userId: UUID,
        request: TeamWire,
    ) = request.teamName?.takeIf(String::isNotBlank)?.let { teamName ->
        teams.save(Team(userId = userId, teamName = teamName))
    } ?: throw BadRequestException("Team name is required")

    fun retrieveTeam(
        userId: UUID,
        teamId: UUID,
    ): Team? =
        if (!userInTeam(userId, teamId)) {
            throw BadRequestException("User ID $userId does not exist in team $teamId roster")
        } else {
            teams.getByTeamId(teamId)
        }

    fun userInTeam(
        userId: UUID,
        teamId: UUID,
    ): Boolean = teamRoster.existsByTeamIdAndUserId(teamId, userId) || teams.getByTeamId(teamId)?.userId == userId

    fun addMember(
        userId: UUID,
        teamId: UUID,
        newMemberEmail: String,
    ) {
        if (!userInTeam(userId, teamId)) {
            throw BadRequestException("User ID $userId does not exist in team $teamId roster")
        } else {
            userProxy.getUser(newMemberEmail)?.let {
                teamRoster.save(TeamRoster(teamId = teamId, userId = it.userId))
            } ?: throw BadRequestException("Could not find user with email $newMemberEmail")
        }
    }

    fun getMembers(
        userId: UUID,
        teamId: UUID,
    ): List<User> {
        if (!userInTeam(userId, teamId)) {
            throw BadRequestException("User ID $userId does not exist in team $teamId roster")
        } else {
            val roster = teamRoster.getAllByTeamId(teamId)
            val teamMemberIds = roster.map { it.userId }
            return userProxy.getUserAccounts(teamMemberIds)
        }
    }

    fun getTeams(userId: UUID): List<Team> {
        val usersTeams = teams.getAllByUserId(userId)
        val memberOfTeams =
            teamRoster.getAllByUserId(userId).map {
                it.teamId!!.let { teamId ->
                    teams.getByTeamId(teamId)
                        ?: throw RuntimeException("Team $teamId does not exist, but there are roster records...")
                }
            }
        return usersTeams + memberOfTeams
    }

    fun createBoard(
        userId: UUID,
        teamId: UUID,
        request: KanbanBoard,
    ) {
        if (!userInTeam(userId, teamId)) {
            throw BadRequestException("User ID $userId does not exist in team $teamId")
        }
        val newTeamBoard = KanbanBoard(teamId = teamId, name = request.name)
        boards.save(newTeamBoard)
        log.info("Board created for team $teamId by user $userId")
    }

    fun getBoards(
        userId: UUID,
        teamId: UUID,
    ): List<KanbanBoard> {
        if (!userInTeam(userId, teamId)) {
            throw BadRequestException("User ID $userId does not exist in team $teamId")
        }
        return boards.getAllByTeamId(teamId)
    }

    fun getBoard(
        userId: UUID,
        teamId: UUID,
        boardId: UUID,
    ): KanbanBoard? {
        if (!userInTeam(userId, teamId)) {
            throw BadRequestException("User ID $userId does not exist in team $teamId")
        }
        return boards.getByBoardIdAndTeamId(boardId, teamId)
    }

    fun getKanbanBoardWorkItems(
        userId: UUID,
        teamId: UUID,
        boardId: UUID,
    ): List<WorkItem>? {
        if (!userInTeam(userId, teamId)) {
            throw BadRequestException("User ID $userId does not exist in team $teamId")
        }
        return boards.getByBoardIdAndTeamId(boardId, teamId)?.let { board -> workItems.getAllByBoardId(board.boardId!!) }
    }

    fun getWorkItem(
        userId: UUID,
        teamId: UUID,
        boardId: UUID,
        workItemId: Long,
    ): WorkItem? {
        if (!userInTeam(userId, teamId)) {
            throw BadRequestException("User ID $userId does not exist in team $teamId")
        }
        return boards.getByBoardIdAndTeamId(boardId, teamId)?.let { board ->
            workItems.getByBoardIdAndWorkItemId(board.boardId!!, workItemId)
        }
    }

    fun createWorkItem(
        userId: UUID,
        teamId: UUID,
        boardId: UUID,
        request: WorkItemWire,
    ) {
        if (!userInTeam(userId, teamId)) {
            throw ForbiddenRequestException("not your board")
        }
        val workItem =
            WorkItem(
                workItemId = workItems.nextWorkItemIdForBoard(boardId),
                boardId = boardId,
                status = request.status,
                title = request.title,
                description = request.description,
            )
        log.debug("Creating work item ${workItem.workItemId}")
        workItems.save(workItem)
    }
}
