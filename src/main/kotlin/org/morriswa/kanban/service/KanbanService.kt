package org.morriswa.kanban.service

import jakarta.transaction.Transactional
import org.morriswa.kanban.entity.KanbanBoard
import org.morriswa.kanban.entity.WorkItemEntity
import org.morriswa.kanban.exception.ForbiddenRequestException
import org.morriswa.kanban.model.WorkItemWire
import org.morriswa.kanban.repo.KanbanBoardRepo
import org.morriswa.kanban.repo.WorkItemRepo
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.util.UUID
import kotlin.reflect.KMutableProperty
import kotlin.reflect.full.memberProperties

@Service
class KanbanService(
    private val kanbanBoards: KanbanBoardRepo,
    private val workItems: WorkItemRepo,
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
        request: WorkItemWire,
    ): WorkItemEntity {
        if (!userOwnsBoard(userId, request.boardId!!)) {
            throw ForbiddenRequestException("not your board")
        }
        val workItemEntity =
            WorkItemEntity(
                workItemId = workItems.nextWorkItemIdForBoard(request.boardId),
                boardId = request.boardId,
                status = request.status!!,
                title = request.title,
                description = request.description,
            )
        log.debug("Creating work item ${workItemEntity.workItemId}")
        return workItems.save(workItemEntity)
    }

    fun getKanbanBoardWorkItems(
        userId: UUID,
        boardId: UUID,
    ): List<WorkItemEntity> {
        if (!userOwnsBoard(userId, boardId)) {
            throw ForbiddenRequestException("not your board")
        }
        return workItems.getAllByBoardId(boardId)
    }

    fun getWorkItem(
        boardId: UUID,
        workItemId: Long,
        userId: UUID,
    ): WorkItemEntity? {
        if (!userOwnsBoard(userId, boardId)) {
            throw ForbiddenRequestException("not your board")
        }
        return workItems.getByBoardIdAndWorkItemId(boardId, workItemId)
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
        workItemId: Long,
        field: String,
        message: String,
    ): WorkItemEntity? {
        if (!WORK_ITEM_UPDATABLE_PROPERTIES.contains(field)) {
            throw ForbiddenRequestException("not updatable field")
        }
        if (!userOwnsBoard(userId, boardId)) {
            throw ForbiddenRequestException("not your board")
        }
        return workItems.getByBoardIdAndWorkItemId(boardId, workItemId)?.let { workItem ->
            val field = workItem::class.memberProperties.firstOrNull { it.name == field } as? KMutableProperty<WorkItemEntity>
            if (field?.setter == null) {
                throw RuntimeException("for some reason we couldnt find or access the field $field")
            }
            field.setter.let {
                it.call(workItem, message)
                return workItems.save(workItem)
            }
        }
    }

    @Transactional
    fun deleteBoard(
        userId: UUID,
        boardId: UUID,
    ) {
        if (!userOwnsBoard(userId, boardId)) {
            throw ForbiddenRequestException("not your board")
        }
        workItems.deleteAllByBoardId(boardId)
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
