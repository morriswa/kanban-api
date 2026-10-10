package org.morriswa.kanban.spring.config

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import org.morriswa.kanban.spring.config.Properties.DatabaseProps
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Profile

/**
 * will provide a Hikari Datasource to be used by JDBC
 *
 * @author William A. Morris
 * @since 2024-01-19
 */
@Configuration
@Profile("!test")
class DatasourceConfig {
    /**
     * Attempts to build the Hikari Datasource to be used by the application for data-access
     * If datasource cannot be configured, service will halt
     *
     * @return a HikariDataSource bean that will be used by JDBC for Data Access
     */
    @Bean
    fun provideHikariDataSource(db: DatabaseProps): HikariDataSource {
        // retrieve database username and password from application config

        val dbUsername = db.username
        val dbPassword = db.password

        // build jdbc connection string
        val jdbcUrl: String
        run {
            // using provided protocol, hostname, port and database
            val connectionString =
                StringBuilder(
                    String.format(
                        "%s://%s:%s/%s",
                        db.protocol,
                        db.hostname,
                        db.port,
                        db.database,
                    ),
                )

            // if additional connection params are required by application
            if (!db.connectionProperties.isEmpty()) {
                // add all params

                connectionString.append("?")
                for (prop in db.connectionProperties) connectionString.append(String.format("%s&", prop))

                // and remove tailing &
                jdbcUrl = connectionString.substring(0, connectionString.length - 1)
            } else { // if no additional connection params are required, return as is
                jdbcUrl = connectionString.toString()
            }
        }

        // input retrieved properties into Hikari Config model
        val databaseConfig = HikariConfig()
        databaseConfig.username = dbUsername
        databaseConfig.password = dbPassword
        databaseConfig.jdbcUrl = jdbcUrl

        // build and return configured datasource
        return HikariDataSource(databaseConfig)
    }
}
