package org.morriswa.kanban.service

import org.morriswa.kanban.entity.KanbanBoard
import org.morriswa.kanban.exception.ForbiddenRequestException
import org.morriswa.kanban.model.CreateWorkItemRequest
import org.morriswa.kanban.model.WorkItem
import org.morriswa.kanban.repo.KanbanBoardRepo
import org.morriswa.kanban.spring.service.WorkItemService
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.util.UUID
import kotlin.reflect.KMutableProperty
import kotlin.reflect.full.memberProperties

@Service
class UserKanbanService(
    private val kanbanBoards: KanbanBoardRepo,
    private val workItemService: WorkItemService,
) {
    private val log = LoggerFactory.getLogger(this.javaClass)

    companion object {
        val WORK_ITEM_UPDATABLE_PROPERTIES = listOf("description", "status", "title")
        val KANBAN_BOARD_UPDATABLE_PROPERTIES = listOf("name", "workItemPrefix")
    }

    fun createKanbanBoard(request: KanbanBoard): KanbanBoard = kanbanBoards.save(request)

    fun getUserKanbanBoards(userId: UUID): List<KanbanBoard> = kanbanBoards.getAllByUserId(userId)

    fun userOwnsBoard(
        userId: UUID,
        boardId: UUID,
        board: KanbanBoard? = null,
    ): Boolean {
        val resolvedBoard = board ?: kanbanBoards.getByBoardId(boardId)
        return resolvedBoard?.userId == userId
    }

    fun createWorkItem(
        userId: UUID,
        boardId: UUID,
        request: CreateWorkItemRequest,
    ) {
        if (!userOwnsBoard(userId, boardId)) {
            throw ForbiddenRequestException("not your board")
        }
        workItemService.create(
            userId,
            boardId,
            request,
        )
    }

    fun getKanbanBoardWorkItems(
        userId: UUID,
        boardId: UUID,
    ): List<WorkItem> {
        if (!userOwnsBoard(userId, boardId)) {
            throw ForbiddenRequestException("not your board")
        }
        return workItemService.getAll(boardId)
    }

    fun getWorkItem(
        boardId: UUID,
        workItemId: Int,
        userId: UUID,
    ): WorkItem? {
        if (!userOwnsBoard(userId, boardId)) {
            throw ForbiddenRequestException("not your board")
        }
        return workItemService.get(boardId, workItemId)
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
        workItemService.update(boardId, workItemId, field, message)
    }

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
            val field = kanbanBoard::class.memberProperties.firstOrNull { it.name == field } as? KMutableProperty<KanbanBoard>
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
