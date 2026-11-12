package org.morriswa.kanban

import net.bytebuddy.utility.RandomString
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.morriswa.kanban.controller.Headers
import org.morriswa.kanban.repo.WorkItemStateMapRepo
import org.morriswa.kanban.repo.WorkItemViewRepo
import org.morriswa.kanban.service.TeamKanbanService
import org.morriswa.kanban.service.TeamService
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.assertj.MockMvcTester
import java.time.Duration
import java.util.UUID

class TeamMvcTests : TestBed() {
    @Autowired
    private lateinit var mvc: MockMvcTester

    @Autowired
    private lateinit var teamService: TeamService

    @Autowired
    private lateinit var teamKanbanService: TeamKanbanService

    @Autowired
    private lateinit var workItemView: WorkItemViewRepo

    @Autowired
    private lateinit var workItemStateMap: WorkItemStateMapRepo

    private fun mvcPostTeams(
        userId: UUID,
        teamName: String,
    ): MockMvcTester.MockMvcRequestBuilder =
        mvc
            .post()
            .uri(
                "/teams",
            ).header(Headers.USER_ID, userId)
            .content(objectMapper.writeValueAsString(mapOf("teamName" to teamName)))
            .contentType(MediaType.APPLICATION_JSON)
            .accept(MediaType.APPLICATION_JSON)

    @Test
    fun createTeam() {
        val userId = UUID.randomUUID()
        val teamName = RandomString.make(20)
        assertThat(
            mvcPostTeams(userId, teamName),
        ).hasStatus(HttpStatus.NO_CONTENT)

        val teams = teamService.getTeams(userId)
        assertEquals(1, teams.size)
        assertEquals(teamName, teams[0].teamName)
        assertEquals(userId, teams[0].userId)
    }

    private fun mvcCreateBoard(
        teamId: UUID,
        userId: UUID,
        boardName: String,
    ): MockMvcTester.MockMvcRequestBuilder =
        mvc
            .post()
            .uri(
                "/team/$teamId/boards",
            ).header(Headers.USER_ID, userId)
            .content(objectMapper.writeValueAsString(mapOf("name" to boardName)))
            .contentType(MediaType.APPLICATION_JSON)
            .accept(MediaType.APPLICATION_JSON)

    @Test
    fun createTeamKanbanBoard() {
        val userId = UUID.randomUUID()
        val teamName = RandomString.make(20)
        val boardName = RandomString.make(20)

        mvcPostTeams(userId, teamName).exchange()
        val team = teamService.getTeams(userId)[0]
        val teamId = team.teamId!!

        assertThat(
            mvcCreateBoard(teamId, userId, boardName),
        ).hasStatus(HttpStatus.NO_CONTENT)

        val boards = teamKanbanService.getBoards(userId, teamId)
        assertEquals(1, boards.size)
        assertEquals(boardName, boards[0].name)
    }

    fun postWorkItem(
        teamId: UUID,
        boardId: UUID,
        userId: UUID,
        workItemTitle: String,
    ): MockMvcTester.MockMvcRequestBuilder =
        mvc
            .post()
            .uri("/team/$teamId/board/$boardId/items")
            .header(Headers.USER_ID, userId)
            .content(
                objectMapper.writeValueAsString(
                    mapOf("title" to workItemTitle),
                ),
            ).contentType(MediaType.APPLICATION_JSON)
            .accept(MediaType.APPLICATION_JSON)

    @Test
    fun createAndUpdateWorkItem() {
        val userId = UUID.randomUUID()
        val teamName = RandomString.make(20)
        val boardName = RandomString.make(20)
        val workItemTitle = RandomString.make(20)

        mvcPostTeams(userId, teamName).exchange()
        val team = teamService.getTeams(userId)[0]
        val teamId = team.teamId!!

        mvcCreateBoard(teamId, userId, boardName).exchange()
        val boards = teamKanbanService.getBoards(userId, teamId)
        val boardId = boards[0].boardId!!

        assertThat(postWorkItem(teamId, boardId, userId, workItemTitle))
            .hasStatus(HttpStatus.NO_CONTENT)

        wait(
            { workItemView.getAllByBoardId(boardId) },
            { it.size == 1 },
            5,
            Duration.ofSeconds(3),
        )
        val workItem =
            teamKanbanService.getKanbanBoardWorkItems(userId, teamId, boardId)[0]
        val workItemId = workItem.workItemId
        val assignedTo = UUID.randomUUID()

        assertThat(
            mvc
                .patch()
                .uri(
                    "/team/$teamId/board/$boardId/item/$workItemId/assignedTo",
                ).header(Headers.USER_ID, userId)
                .content(objectMapper.writeValueAsString(mapOf("message" to assignedTo)))
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON),
        ).hasStatus(HttpStatus.NO_CONTENT)

        wait(
            { workItemView.getByBoardIdAndWorkItemId(boardId, workItemId) },
            { it?.assignedTo != null },
            5,
            Duration.ofSeconds(3),
        )
        val updatedWorkItem = teamKanbanService.getWorkItem(userId, teamId, boardId, workItemId)
        assertEquals(assignedTo, updatedWorkItem?.assignedTo)
        assertEquals(workItemTitle, updatedWorkItem?.title)
        assertEquals("todo", updatedWorkItem?.status)
        assertEquals(boardId, updatedWorkItem?.boardId)
        assertEquals(workItem.dateCreated, updatedWorkItem?.dateCreated)
        assertEquals(userId, updatedWorkItem?.createdBy)
    }
}
