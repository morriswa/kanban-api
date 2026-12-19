package org.morriswa.kanban.service

import org.morriswa.kanban.entity.KanbanBoard
import org.morriswa.kanban.exception.BadRequestException
import org.morriswa.kanban.exception.ForbiddenRequestException
import org.morriswa.kanban.model.GenericMessage
import org.morriswa.kanban.repo.KanbanBoardRepo
import org.morriswa.kanban.service.UserKanbanService.Companion.KANBAN_BOARD_UPDATABLE_PROPERTIES
import org.morriswa.kanban.workitem.CreateWorkItemRequest
import org.morriswa.kanban.workitem.WorkItem
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.util.UUID
import kotlin.reflect.KMutableProperty
import kotlin.reflect.full.memberProperties

@Service
class TeamKanbanService(
    private val boards: KanbanBoardRepo,
    private val teamMemberService: TeamMemberService,
    private val workItemService: WorkItemService,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    fun createBoard(
        userId: UUID,
        teamId: UUID,
        request: KanbanBoard,
    ): KanbanBoard? {
        if (!teamMemberService.isMember(teamId, userId)) {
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
        if (!teamMemberService.isMember(teamId, userId)) {
            throw BadRequestException("User ID $userId does not exist in team $teamId")
        }
        return boards.getAllByTeamId(teamId)
    }

    fun getBoard(
        userId: UUID,
        teamId: UUID,
        boardId: UUID,
    ): KanbanBoard? {
        if (!teamMemberService.isMember(teamId, userId)) {
            throw BadRequestException("User ID $userId does not exist in team $teamId")
        }
        return boards.getByBoardIdAndTeamId(boardId, teamId)
    }

    fun getKanbanBoardWorkItems(
        userId: UUID,
        teamId: UUID,
        boardId: UUID,
    ): List<WorkItem> {
        if (!teamMemberService.isMember(teamId, userId)) {
            throw BadRequestException("User ID $userId does not exist in team $teamId")
        }
        return workItemService.getAll(boardId)
    }

    fun createWorkItem(
        userId: UUID,
        teamId: UUID,
        boardId: UUID,
        request: CreateWorkItemRequest,
    ) {
        if (!teamMemberService.isMember(teamId, userId)) {
            throw BadRequestException("User ID $userId does not exist in team $teamId")
        }
        boards.getByBoardIdAndTeamId(boardId, teamId)?.let { board ->
            workItemService.create(
                userId,
                boardId,
                request,
            )
        } ?: throw BadRequestException("didnt find the requested team board $boardId and team $teamId")
    }

    fun getWorkItem(
        userId: UUID,
        teamId: UUID,
        boardId: UUID,
        workItemId: Int,
    ): WorkItem? {
        if (!teamMemberService.isMember(teamId, userId)) {
            throw BadRequestException("User ID $userId does not exist in team $teamId")
        }
        return boards.getByBoardIdAndTeamId(boardId, teamId)?.let { board ->
            return workItemService.get(requireNotNull(board.boardId), workItemId)
        }
    }

    fun updateWorkItemField(
        userId: UUID,
        teamId: UUID,
        boardId: UUID,
        workItemId: Int,
        field: String,
        message: String,
    ) {
        if (!teamMemberService.isMember(teamId, userId)) {
            throw BadRequestException("User ID $userId does not exist in team $teamId")
        }
        boards.getByBoardIdAndTeamId(boardId, teamId)?.let { board ->
            workItemService.update(
                boardId,
                workItemId,
                field,
                message,
            )
        }
    }

    fun updateBoardSetting(
        userId: UUID,
        teamId: UUID,
        boardId: UUID,
        field: String,
        request: GenericMessage,
    ): KanbanBoard? {
        if (!KANBAN_BOARD_UPDATABLE_PROPERTIES.contains(field)) {
            throw ForbiddenRequestException("not updatable field")
        }
        if (!teamMemberService.isMember(teamId, userId)) {
            throw ForbiddenRequestException("not a member of this team")
        }
        return boards.getByBoardIdAndTeamId(boardId, teamId)?.let { kanbanBoard ->
            val field = kanbanBoard::class.memberProperties.firstOrNull { it.name == field } as? KMutableProperty<KanbanBoard>
            if (field?.setter == null) {
                throw RuntimeException("for some reason we couldnt find or access the field $field")
            }
            field.setter.let {
                it.call(kanbanBoard, request.message)
                return boards.save(kanbanBoard)
            }
        }
    }
}
