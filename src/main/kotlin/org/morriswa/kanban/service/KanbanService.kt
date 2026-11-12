package org.morriswa.kanban.service

import jakarta.transaction.Transactional
import org.morriswa.kanban.commandhandler.WorkItemCommandHandler
import org.morriswa.kanban.entity.KanbanBoard
import org.morriswa.kanban.entity.WorkItemEntity
import org.morriswa.kanban.exception.ForbiddenRequestException
import org.morriswa.kanban.model.CreateWorkItemCommand
import org.morriswa.kanban.model.UpdateWorkItemCommand
import org.morriswa.kanban.model.WorkItem
import org.morriswa.kanban.model.WorkItemWire
import org.morriswa.kanban.model.toWire
import org.morriswa.kanban.repo.KanbanBoardRepo
import org.morriswa.kanban.repo.WorkItemViewRepo
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.util.UUID
import kotlin.reflect.KMutableProperty
import kotlin.reflect.full.memberProperties

@Service
class KanbanService(
    private val kanbanBoards: KanbanBoardRepo,
    private val workItemCommandHandler: WorkItemCommandHandler,
    private val workItemView: WorkItemViewRepo,
) {
    private val log = LoggerFactory.getLogger(this.javaClass)

    companion object {
        val WORK_ITEM_UPDATABLE_PROPERTIES = listOf("description", "status", "title")
        val KANBAN_BOARD_UPDATABLE_PROPERTIES = listOf("name", "workItemPrefix")
    }

    fun createKanbanBoard(request: KanbanBoard): KanbanBoard = kanbanBoards.save(request)

    fun getUserKanbanBoards(userId: UUID): List<KanbanBoard> = kanbanBoards.getAllByUserId(userId)

    private fun userOwnsBoard(
        userId: UUID,
        boardId: UUID,
        board: KanbanBoard? = null,
    ): Boolean {
        val resolvedBoard = board ?: kanbanBoards.getByBoardId(boardId)
        return resolvedBoard?.userId == userId
    }

    @Transactional
    fun createWorkItem(
        userId: UUID,
        boardId: UUID,
        request: WorkItemWire,
    ) {
        if (!userOwnsBoard(userId, request.boardId!!)) {
            throw ForbiddenRequestException("not your board")
        }
        workItemCommandHandler.createItem(
            CreateWorkItemCommand(
                assignedTo = request.assignedTo,
                status = request.status ?: "todo",
                title = request.title,
                description = request.description,
                createdBy = userId,
                boardId = boardId,
            ),
        )
    }

    fun getKanbanBoardWorkItems(
        userId: UUID,
        boardId: UUID,
    ): List<WorkItem> {
        if (!userOwnsBoard(userId, boardId)) {
            throw ForbiddenRequestException("not your board")
        }
        return workItemView.getAllByBoardId(boardId).map { it.toWire() }
    }

    fun getWorkItem(
        boardId: UUID,
        workItemId: Int,
        userId: UUID,
    ): WorkItem? {
        if (!userOwnsBoard(userId, boardId)) {
            throw ForbiddenRequestException("not your board")
        }
        return workItemView.getByBoardIdAndWorkItemId(boardId, workItemId)?.toWire()
    }

    fun getKanbanBoard(
        boardId: UUID,
        userId: UUID,
    ): KanbanBoard? {
        if (!userOwnsBoard(userId, boardId)) {
            throw ForbiddenRequestException("not your board")
        }
        return kanbanBoards.getByBoardId(boardId)
    }

    @Suppress("UNCHECKED_CAST")
    fun updateWorkItemField(
        userId: UUID,
        boardId: UUID,
        workItemId: Int,
        field: String,
        message: String,
    ) {
        if (!WORK_ITEM_UPDATABLE_PROPERTIES.contains(field)) {
            throw ForbiddenRequestException("not updatable field")
        }
        if (!userOwnsBoard(userId, boardId)) {
            throw ForbiddenRequestException("not your board")
        }
        workItemCommandHandler.updateItem(
            UpdateWorkItemCommand(
                boardId = boardId,
                workItemId = workItemId,
                field = field,
                value = message,
            ),
        )
    }

    @Transactional
    fun deleteBoard(
        userId: UUID,
        boardId: UUID,
    ) {
        if (!userOwnsBoard(userId, boardId)) {
            throw ForbiddenRequestException("not your board")
        }
        // TODO delete logic
        // workItems.deleteAllByBoardId(boardId)
        kanbanBoards.deleteByUserIdAndBoardId(userId, boardId)
    }

    @Suppress("UNCHECKED_CAST", "DuplicatedCode")
    fun updateKanbanBoardField(
        userId: UUID,
        boardId: UUID,
        field: String,
        message: String,
    ): KanbanBoard? {
        if (!KANBAN_BOARD_UPDATABLE_PROPERTIES.contains(field)) {
            throw ForbiddenRequestException("not updatable field")
        }
        if (!userOwnsBoard(userId, boardId)) {
            throw ForbiddenRequestException("not your board")
        }
        return kanbanBoards.getByBoardId(boardId)?.let { kanbanBoard ->
            val field = kanbanBoard::class.memberProperties.firstOrNull { it.name == field } as? KMutableProperty<WorkItemEntity>
            if (field?.setter == null) {
                throw RuntimeException("for some reason we couldnt find or access the field $field")
            }
            field.setter.let {
                it.call(kanbanBoard, message)
                return kanbanBoards.save(kanbanBoard)
            }
        }
    }
}
