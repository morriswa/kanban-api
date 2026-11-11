package org.morriswa.kanban.service

import org.morriswa.kanban.dao.KanbanBoardRepo
import org.morriswa.kanban.entity.KanbanBoard
import org.morriswa.kanban.exception.BadRequestException
import org.morriswa.kanban.model.CreateWorkItemPayload
import org.morriswa.kanban.model.UpdateWorkItemPayload
import org.morriswa.kanban.model.WorkItemAggSum
import org.morriswa.kanban.model.WorkItemWire
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class TeamKanbanService(
    private val boards: KanbanBoardRepo,
    private val teamService: TeamService,
    private val workItemLifecycleManager: WorkItemLifecycleManager,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    fun createBoard(
        userId: UUID,
        teamId: UUID,
        request: KanbanBoard,
    ): KanbanBoard? {
        if (!teamService.userInTeam(userId, teamId)) {
            throw BadRequestException("User ID $userId does not exist in team $teamId")
        }
        val newTeamBoard = KanbanBoard(teamId = teamId, name = request.name)
        val saved = boards.save(newTeamBoard)
        log.info("Board created for team $teamId by user $userId")
        return saved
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
    ): List<WorkItemAggSum> {
        if (!teamService.userInTeam(userId, teamId)) {
            throw BadRequestException("User ID $userId does not exist in team $teamId")
        }
        return workItemLifecycleManager.getWorkItems(boardId)
    }

    fun createWorkItem(
        userId: UUID,
        teamId: UUID,
        boardId: UUID,
        request: WorkItemWire,
    ): WorkItemAggSum? {
        if (!teamService.userInTeam(userId, teamId)) {
            throw BadRequestException("User ID $userId does not exist in team $teamId")
        }
        return boards.getByBoardIdAndTeamId(boardId, teamId)?.let { board ->
            return workItemLifecycleManager.createItem(
                board.boardId!!,
                CreateWorkItemPayload(
                    assignedTo = request.assignedTo,
                    status = request.status ?: "todo",
                    title = request.title,
                    description = request.description,
                    createdBy = userId,
                ),
            )
        }
    }

    fun getWorkItem(
        userId: UUID,
        teamId: UUID,
        boardId: UUID,
        workItemId: Int,
    ): WorkItemAggSum? {
        if (!teamService.userInTeam(userId, teamId)) {
            throw BadRequestException("User ID $userId does not exist in team $teamId")
        }
        return boards.getByBoardIdAndTeamId(boardId, teamId)?.let { board ->
            return workItemLifecycleManager.getWorkItem(board.boardId!!, workItemId)
        }
    }

    fun updateWorkItemField(
        userId: UUID,
        teamId: UUID,
        boardId: UUID,
        workItemId: Int,
        field: String,
        message: String,
    ): WorkItemAggSum? {
        if (!teamService.userInTeam(userId, teamId)) {
            throw BadRequestException("User ID $userId does not exist in team $teamId")
        }
        return boards.getByBoardIdAndTeamId(boardId, teamId)?.let { board ->
            return workItemLifecycleManager.updateItem(
                board.boardId!!,
                workItemId,
                UpdateWorkItemPayload(field = field, value = message),
            )
        }
    }
}
