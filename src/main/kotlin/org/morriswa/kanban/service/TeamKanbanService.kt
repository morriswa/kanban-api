package org.morriswa.kanban.service

import org.morriswa.kanban.dao.KanbanBoardRepo
import org.morriswa.kanban.entity.KanbanBoard
import org.morriswa.kanban.exception.BadRequestException
import org.morriswa.kanban.model.WorkItemWire
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class TeamKanbanService(
    private val boards: KanbanBoardRepo,
    private val teamService: TeamService,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    fun createBoard(
        userId: UUID,
        teamId: UUID,
        request: KanbanBoard,
    ) {
        if (!teamService.userInTeam(userId, teamId)) {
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
        if (!teamService.userInTeam(userId, teamId)) {
            throw BadRequestException("User ID $userId does not exist in team $teamId")
        }
        return boards.getAllByTeamId(teamId)
    }

    fun getBoard(
        userId: UUID,
        teamId: UUID,
        boardId: UUID,
    ): KanbanBoard? {
        if (!teamService.userInTeam(userId, teamId)) {
            throw BadRequestException("User ID $userId does not exist in team $teamId")
        }
        return boards.getByBoardIdAndTeamId(boardId, teamId)
    }

    fun getKanbanBoardWorkItems(
        userId: UUID,
        teamId: UUID,
        boardId: UUID,
    ): Any? {
        TODO("ed")
    }

    fun createWorkItem(
        userId: UUID,
        teamId: UUID,
        boardId: UUID,
        request: WorkItemWire,
    ) {
        TODO("ed")
    }

    fun getWorkItem(
        userId: UUID,
        teamId: UUID,
        boardId: UUID,
        workItemId: Long,
    ): Any? {
        TODO("ed")
    }

    fun updateWorkItemField(
        userId: UUID,
        teamId: UUID,
        boardId: UUID,
        workItemId: Long,
        field: String,
        message: String,
    ): Any? {
        TODO("ED")
    }
}
