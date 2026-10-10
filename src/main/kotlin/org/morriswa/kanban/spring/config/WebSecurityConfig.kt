package org.morriswa.kanban.spring.config

import lombok.extern.slf4j.Slf4j
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpHeaders
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.web.SecurityFilterChain
import org.springframework.web.cors.CorsConfiguration
import org.springframework.web.cors.CorsConfigurationSource
import org.springframework.web.cors.UrlBasedCorsConfigurationSource

/**
 * will provide all security config for the application
 *
 * @author William A. Morris
 * @since 2024-01-19
 */
@Slf4j
@Configuration
@EnableWebSecurity // Enables Spring Security for this application
@EnableMethodSecurity
class WebSecurityConfig {
    /**
     * Returns all Cors (Cross Origin Resource Sharing) Configuration for the application
     *
     * @return fully configured Cors Object, ready to be injected into Security Filter
     */
    @Bean
    fun corsConfigurationSource(config: Properties.CorsProps): CorsConfigurationSource {
        // configuration for Secured Routes

        val secureRoutesCors: CorsConfiguration =
            object : CorsConfiguration() {
                init {
                    allowedOrigins = config.getAllowedOrigins()
                    allowedMethods = listOf("GET", "POST", "PATCH", "DELETE", "OPTIONS")
                    allowedHeaders =
                        listOf(
                            HttpHeaders.CONTENT_TYPE,
                            HttpHeaders.CONTENT_LENGTH,
                            HttpHeaders.AUTHORIZATION,
                        )
                    allowCredentials = true
                }
            }

        // cors configuration will vary based on url
        val sources = UrlBasedCorsConfigurationSource()

        // register all routes with secured cors config
        sources.registerCorsConfiguration("/**", secureRoutesCors)

        // return fully configured cors source
        return sources
    }

    @Bean
    @Throws(Exception::class)
    fun configure(
        http: HttpSecurity,
        corsConfigurationSource: CorsConfigurationSource?,
    ): SecurityFilterChain? {
        http // All http requests will...
            // Be rejected unless
            .authorizeHttpRequests { authorize ->
                // feeds-api behind edge
                authorize.requestMatchers("/**").permitAll()
            }
            // http requests will not use csrf protection, as jwt will track our session info
            .csrf { obj -> obj.disable() } // http requests will use defined cors rules
            .cors { cors -> cors.configurationSource(corsConfigurationSource) }
        // build http security object, and return if no errors are encountered
        return http.build()
    }
}
