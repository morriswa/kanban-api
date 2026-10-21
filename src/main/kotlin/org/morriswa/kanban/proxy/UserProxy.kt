package org.morriswa.kanban.proxy

import org.morriswa.kanban.model.User
import org.morriswa.kanban.spring.config.Properties.AwsProxyConfig
import org.springframework.stereotype.Service
import org.springframework.web.client.RestClient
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

    fun getUsers(userIds: List<UUID>): List<User> =
        client
            .get()
            .uri {
                it
                    .path(
                        "/admin/bulk-user",
                    ).queryParam("userIds", userIds.joinToString())
                    .build()
            }.retrieve()
            .body<List<User>>() ?: throw RuntimeException("UserProxy.getUsers returned abnormally")
}
