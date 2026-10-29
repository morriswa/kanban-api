package org.morriswa.kanban.service

import org.morriswa.kanban.dao.KanbanBoardRepo
import org.morriswa.kanban.dao.WorkItemRepo
import org.morriswa.kanban.entity.KanbanBoard
import org.morriswa.kanban.entity.WorkItem
import org.morriswa.kanban.exception.BadRequestException
import org.morriswa.kanban.exception.ForbiddenRequestException
import org.morriswa.kanban.model.WorkItemWire
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.util.UUID
import kotlin.reflect.KMutableProperty
import kotlin.reflect.full.memberProperties

@Service
class TeamKanbanService(
    private val boards: KanbanBoardRepo,
    private val workItems: WorkItemRepo,
    private val teamService: TeamService,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    companion object {
        val WORK_ITEM_UPDATABLE_PROPERTIES = listOf("description", "status", "title", "assignedTo")
    }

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
    ): List<WorkItem>? {
        if (!teamService.userInTeam(userId, teamId)) {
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
        if (!teamService.userInTeam(userId, teamId)) {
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
        if (!teamService.userInTeam(userId, teamId)) {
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

    @Suppress("UNCHECKED_CAST", "DuplicatedCode")
    fun updateWorkItemField(
        userId: UUID,
        teamId: UUID,
        boardId: UUID,
        workItemId: Long,
        field: String,
        message: String,
    ): WorkItem? {
        if (!WORK_ITEM_UPDATABLE_PROPERTIES.contains(field)) {
            throw ForbiddenRequestException("not updatable field")
        }
        if (!teamService.userInTeam(userId, boardId)) {
            throw ForbiddenRequestException("not your board")
        }
        return boards.getByBoardIdAndTeamId(boardId, teamId)?.let { board ->
            return workItems.getByBoardIdAndWorkItemId(board.boardId!!, workItemId)?.let { workItem ->
                val field =
                    workItem::class.memberProperties.firstOrNull { it.name == field } as? KMutableProperty<WorkItem>
                if (field?.setter == null) {
                    throw RuntimeException("for some reason we couldnt find or access the field $field")
                }
                field.setter.let {
                    it.call(workItem, message)
                    return workItems.save(workItem)
                }
            }
        }
    }
}
