package org.morriswa.kanban.proxy

import org.morriswa.kanban.model.User
import org.morriswa.kanban.spring.config.Properties.AwsProxyConfig
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.web.client.RestClient
import org.springframework.web.client.RestClientResponseException
import org.springframework.web.client.body
import java.util.UUID

@Service
class UserProxy(
    config: AwsProxyConfig,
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

    fun getUser(email: String): User? =
        try {
            client
                .get()
                .uri {
                    it
                        .path(
                            "/admin/user",
                        ).queryParam("email", email)
                        .build()
                }.retrieve()
                .body<User>()
        } catch (ex: RestClientResponseException) {
            if (ex.statusCode == HttpStatus.NOT_FOUND) {
                return null
            }
            throw ex
        }
}
