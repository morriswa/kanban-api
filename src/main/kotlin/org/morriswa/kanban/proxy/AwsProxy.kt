package org.morriswa.kanban.proxy

import lombok.extern.slf4j.Slf4j
import org.morriswa.kanban.spring.config.Properties.AwsProxyConfig
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.util.LinkedMultiValueMap
import org.springframework.web.client.RestClient
import org.springframework.web.client.RestClientResponseException
import org.springframework.web.client.body
import org.springframework.web.multipart.MultipartFile
import java.util.function.Function

@Slf4j
@Service
class AwsProxy(
    config: AwsProxyConfig,
    @param:Value($$"${spring.application.name}") private val applicationName: String,
) {
    private val client: RestClient =
        RestClient
            .builder()
            .baseUrl(String.format("%s://%s:%s", config.protocol, config.hostname, config.port))
            .build()

    fun getObjectURL(
        key: String,
        seconds: Long,
    ): String? {
        try {
            return client
                .method(HttpMethod.GET)
                .uri(
                    Function { uri ->
                        uri
                            .path("/s3")
                            .queryParam("applicationName", applicationName)
                            .queryParam("objectKey", key)
                            .queryParam("seconds", seconds)
                            .build()
                    },
                ).retrieve()
                .body<String>()
        } catch (ex: RestClientResponseException) {
            if (ex.statusCode == HttpStatus.NOT_FOUND) {
                return null
            }
            throw ex
        }
    }

    fun putObject(
        key: String,
        file: MultipartFile,
    ) {
        val body = LinkedMultiValueMap<String, Any>()
        body.add("file", file.resource)

        client
            .post()
            .uri(
                Function { uri ->
                    uri
                        .path("/s3")
                        .queryParam("applicationName", applicationName)
                        .queryParam("objectKey", key)
                        .build()
                },
            ).body(body)
            .retrieve()
            .toBodilessEntity()
    }

    fun deleteObject(key: String) {
        client
            .delete()
            .uri { uri ->
                uri
                    .path("/s3")
                    .queryParam("applicationName", applicationName)
                    .queryParam("objectKey", key)
                    .build()
            }.retrieve()
            .toBodilessEntity()
    }
}
