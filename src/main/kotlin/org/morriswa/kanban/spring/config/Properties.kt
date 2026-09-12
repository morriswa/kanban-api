package org.morriswa.kanban.spring.config

import org.springframework.boot.context.properties.ConfigurationProperties

class Properties {
    @ConfigurationProperties(prefix = "db")
    data class DatabaseProps(
        val protocol: String,
        val hostname: String,
        val port: String,
        val database: String,
        val username: String,
        val password: String,
        val connectionProperties: List<String> = emptyList()
    );

    @ConfigurationProperties(prefix = "cors")
    data class CorsProps(private val allowedOrigins: String) {
        fun getAllowedOrigins(): List<String> {
            return allowedOrigins.split(",").map(String::trim).toList();
        }
    }

    @ConfigurationProperties(prefix = "aws-api")
    data class AwsProxyConfig(
        val protocol: String = "http",
        val hostname: String,
        val port: String
    )
}