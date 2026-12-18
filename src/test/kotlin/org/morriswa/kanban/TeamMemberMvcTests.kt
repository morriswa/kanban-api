package org.morriswa.kanban

import io.temporal.client.WorkflowClient
import io.temporal.client.WorkflowStub
import io.temporal.testing.TestWorkflowEnvironment
import net.bytebuddy.utility.RandomString
import org.assertj.core.api.Assertions.assertThat
import org.awaitility.Awaitility.await
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mockito.`when`
import org.morriswa.kanban.controller.Headers
import org.morriswa.kanban.entity.Team
import org.morriswa.kanban.model.User
import org.morriswa.kanban.proxy.UserProxy
import org.morriswa.kanban.repo.TeamMemberViewRepo
import org.morriswa.kanban.teammember.AddTeamMemberWorkflow
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.ConfigurableApplicationContext
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.assertj.MockMvcTester
import tools.jackson.core.type.TypeReference
import java.time.Duration
import java.util.UUID

class TeamMemberMvcTests : TestBed() {
    @Autowired
    private lateinit var mvc: MockMvcTester

    @Autowired
    private lateinit var teamMemberViews: TeamMemberViewRepo

    @MockitoBean
    private lateinit var userProxy: UserProxy

    @Autowired
    private lateinit var workflowClient: WorkflowClient

    @Autowired
    private lateinit var applicationContext: ConfigurableApplicationContext

    @Autowired
    private lateinit var testWorkflowEnvironment: TestWorkflowEnvironment

    @BeforeEach
    fun setUp() {
        // Required so Temporal Spring Boot workers start polling the test environment
        applicationContext.start()
    }

    private fun setupUser(
        userId: UUID,
        email: String,
        displayName: String = RandomString.make(20),
        profileImageURL: String? = null,
    ) {
        val user =
            User(
                userId = userId,
                email = email,
                displayName = displayName,
                profileImageURL = profileImageURL,
            )
        `when`(userProxy.getUser(email)).thenReturn(user)
    }

    private fun setupBulkUsers(users: List<User>) {
        `when`(userProxy.getUserAccounts(users.map { it.userId })).thenReturn(users)
    }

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

    private fun mvcGetTeams(userId: UUID): MockMvcTester.MockMvcRequestBuilder =
        mvc
            .get()
            .uri(
                "/teams",
            ).header(Headers.USER_ID, userId)
            .contentType(MediaType.APPLICATION_JSON)
            .accept(MediaType.APPLICATION_JSON)

    private fun mvcGetTeamMembers(
        teamId: UUID,
        userId: UUID,
    ): MockMvcTester.MockMvcRequestBuilder =
        mvc
            .get()
            .uri(
                "/team/$teamId/members",
            ).header(Headers.USER_ID, userId)
            .contentType(MediaType.APPLICATION_JSON)
            .accept(MediaType.APPLICATION_JSON)

    private fun mvcPostInviteMember(
        invitingUserId: UUID,
        teamId: UUID,
        inviteeEmail: String,
    ): MockMvcTester.MockMvcRequestBuilder =
        mvc
            .post()
            .uri(
                "/team/$teamId/invite",
            ).header(Headers.USER_ID, invitingUserId)
            .content(objectMapper.writeValueAsString(mapOf("message" to inviteeEmail)))
            .contentType(MediaType.APPLICATION_JSON)
            .accept(MediaType.APPLICATION_JSON)

    private fun mvcPostAcceptInvite(
        userId: UUID,
        teamId: UUID,
    ): MockMvcTester.MockMvcRequestBuilder =
        mvc
            .post()
            .uri(
                "/team/$teamId/accept-invite",
            ).header(Headers.USER_ID, userId)
            .contentType(MediaType.APPLICATION_JSON)
            .accept(MediaType.APPLICATION_JSON)

    private fun mvcPostDenyInvite(
        userId: UUID,
        teamId: UUID,
    ): MockMvcTester.MockMvcRequestBuilder =
        mvc
            .post()
            .uri(
                "/team/$teamId/deny-invite",
            ).header(Headers.USER_ID, userId)
            .contentType(MediaType.APPLICATION_JSON)
            .accept(MediaType.APPLICATION_JSON)

    @Test
    fun inviteUserToTeamAndTheyAccept() {
        val invitingUserId = UUID.randomUUID()
        val invitingUserEmail = RandomString.make(20)
        setupUser(invitingUserId, invitingUserEmail)
        val teamName = RandomString.make(20)
        assertThat(
            mvcPostTeams(invitingUserId, teamName),
        ).hasStatus(HttpStatus.NO_CONTENT)
        val teamId =
            mvcGetTeams(invitingUserId)
                .exchange()
                .response
                .contentAsString
                .let { objectMapper.readValue(it, object : TypeReference<List<Team>>() {}) }
                .first()
                .teamId!!

        val inviteeUserId = UUID.randomUUID()
        val inviteeEmail = RandomString.make(20)
        setupUser(inviteeUserId, inviteeEmail)
        assertThat(
            mvcPostInviteMember(invitingUserId, teamId, inviteeEmail),
        ).hasStatus(HttpStatus.NO_CONTENT)

        await()
            .atMost(Duration.ofSeconds(5))
            .pollInterval(Duration.ofSeconds(1))
            .untilAsserted {
                assertThat(
                    mvcPostAcceptInvite(inviteeUserId, teamId),
                ).hasStatus(HttpStatus.NO_CONTENT)
            }

        setupBulkUsers(
            listOf(
                User(
                    userId = invitingUserId,
                    email = invitingUserEmail,
                    displayName = RandomString.make(20),
                    profileImageURL = null,
                ),
                User(
                    userId = inviteeUserId,
                    email = inviteeEmail,
                    displayName = RandomString.make(20),
                    profileImageURL = null,
                ),
            ),
        )
        val memberUsers: List<User> =
            mvcGetTeamMembers(teamId, invitingUserId)
                .exchange()
                .mvcResult.response.contentAsString
                .let { objectMapper.readValue(it, object : TypeReference<List<User>>() {}) }
        val memberUserIds = memberUsers.map { it.userId }
        assertThat {
            memberUserIds.contains(invitingUserId) && memberUserIds.contains(inviteeUserId)
        }
    }

    @Test
    fun inviteUserToTeamAndTheyDeny() {
        val invitingUserId = UUID.randomUUID()
        val invitingUserEmail = RandomString.make(20)
        setupUser(invitingUserId, invitingUserEmail)
        val teamName = RandomString.make(20)
        assertThat(
            mvcPostTeams(invitingUserId, teamName),
        ).hasStatus(HttpStatus.NO_CONTENT)
        val teamId =
            mvcGetTeams(invitingUserId)
                .exchange()
                .response
                .contentAsString
                .let { objectMapper.readValue(it, object : TypeReference<List<Team>>() {}) }
                .first()
                .teamId!!

        val inviteeUserId = UUID.randomUUID()
        val inviteeEmail = RandomString.make(20)
        setupUser(inviteeUserId, inviteeEmail)
        assertThat(
            mvcPostInviteMember(invitingUserId, teamId, inviteeEmail),
        ).hasStatus(HttpStatus.NO_CONTENT)

        await()
            .atMost(Duration.ofSeconds(5))
            .pollInterval(Duration.ofSeconds(1))
            .untilAsserted {
                assertThat(
                    mvcPostDenyInvite(inviteeUserId, teamId),
                ).hasStatus(HttpStatus.NO_CONTENT)
            }

        setupBulkUsers(
            listOf(
                User(
                    userId = invitingUserId,
                    email = invitingUserEmail,
                    displayName = RandomString.make(20),
                    profileImageURL = null,
                ),
            ),
        )
        val memberUsers: List<User> =
            mvcGetTeamMembers(teamId, invitingUserId)
                .exchange()
                .mvcResult.response.contentAsString
                .let { objectMapper.readValue(it, object : TypeReference<List<User>>() {}) }
        val memberUserIds = memberUsers.map { it.userId }
        assertEquals(1, memberUserIds.size)
        assertTrue(memberUserIds.contains(invitingUserId))
        assertFalse(memberUserIds.contains(inviteeUserId))
    }

    @Test
    fun inviteUserToTeamAndItTimesOut() {
        val invitingUserId = UUID.randomUUID()
        val invitingUserEmail = RandomString.make(20)
        setupUser(invitingUserId, invitingUserEmail)
        val teamName = RandomString.make(20)
        assertThat(
            mvcPostTeams(invitingUserId, teamName),
        ).hasStatus(HttpStatus.NO_CONTENT)
        val teamId =
            mvcGetTeams(invitingUserId)
                .exchange()
                .response
                .contentAsString
                .let { objectMapper.readValue(it, object : TypeReference<List<Team>>() {}) }
                .first()
                .teamId!!

        val inviteeUserId = UUID.randomUUID()
        val inviteeEmail = RandomString.make(20)
        setupUser(inviteeUserId, inviteeEmail)

        assertThat(
            mvcPostInviteMember(invitingUserId, teamId, inviteeEmail),
        ).hasStatus(HttpStatus.NO_CONTENT)

        var workflowId: UUID? = null
        await().atMost(Duration.ofSeconds(5)).untilAsserted {
            workflowId = teamMemberViews.getByTeamIdAndUserId(teamId, inviteeUserId)?.inviteId
            assertNotNull(workflowId)
        }

        val workflow = workflowClient.newWorkflowStub(AddTeamMemberWorkflow::class.java, "add-team-member-$workflowId")
        testWorkflowEnvironment.sleep(Duration.ofDays(1))
        WorkflowStub.fromTyped(workflow).getResult(Void::class.java)

        assertEquals(
            "RESOLVED_EXPIRED",
            workflow.getWorkflowStatus(),
        )

        val inviteIdFromService = teamMemberViews.getByTeamIdAndUserId(teamId, inviteeUserId)
        assertEquals(
            "DENIED",
            inviteIdFromService?.status,
        )
    }
}
