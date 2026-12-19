package org.morriswa.kanban.proxy

import org.morriswa.core.model.User
import org.morriswa.kanban.config.UserProxyConfig
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.web.client.RestClient
import org.springframework.web.client.RestClientResponseException
import org.springframework.web.client.body
import java.util.UUID

@Service
class UserProxy(
    config: UserProxyConfig,
) {
    private val client: RestClient =
        RestClient
            .builder()
            .baseUrl("${config.protocol}://${config.hostname}:${config.port}")
            .build()

    fun getUserAccounts(userIds: List<UUID>): List<User> =
        client
            .get()
            .uri {
                it
                    .path(
                        "/admin/user-accounts",
                    ).queryParam("userIds", userIds.joinToString())
                    .build()
            }.retrieve()
            .body<List<User>>() ?: throw RuntimeException("UserProxy.getUserAccounts returned abnormally")

    fun getUser(userId: UUID): User? =
        try {
            client
                .get()
                .uri {
                    it
                        .path(
                            "/admin/user",
                        ).queryParam("userId", userId)
                        .build()
                }.retrieve()
                .body<User>()
        } catch (ex: RestClientResponseException) {
            if (ex.statusCode == HttpStatus.NOT_FOUND) {
                return null
            }
            throw ex
        }

    fun searchUserAccountsByEmail(email: String): List<User> =
        client
            .get()
            .uri {
                it
                    .path(
                        "/admin/user-search",
                    ).queryParam("email", email)
                    .build()
            }.retrieve()
            .body<List<User>>() ?: throw RuntimeException("user-api returned unexpectedly")
}
