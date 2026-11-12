package org.morriswa.kanban

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration
import org.springframework.boot.persistence.autoconfigure.EntityScan
import org.springframework.boot.runApplication
import org.springframework.boot.security.autoconfigure.UserDetailsServiceAutoConfiguration
import org.springframework.data.jpa.repository.config.EnableJpaRepositories
import org.springframework.transaction.annotation.EnableTransactionManagement

@EnableTransactionManagement
@EnableJpaRepositories
@EntityScan
@ConfigurationPropertiesScan
@SpringBootApplication(
    exclude = [DataSourceAutoConfiguration::class, UserDetailsServiceAutoConfiguration::class],
)
class Application

fun main(args: Array<String>) {
    runApplication<Application>(*args)
}
