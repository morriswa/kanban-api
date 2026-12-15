package org.morriswa.kanban.config

import io.temporal.common.converter.DataConverter
import io.temporal.common.converter.DefaultDataConverter
import io.temporal.common.converter.Jackson3JsonPayloadConverter
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Primary
import tools.jackson.databind.json.JsonMapper

@Configuration
class TemporalJacksonConfig {
    @Bean
    @Primary
    fun mainDataConverter(jsonMapper: JsonMapper): DataConverter =
        DefaultDataConverter
            .newDefaultInstance()
            .withPayloadConverterOverrides(Jackson3JsonPayloadConverter(jsonMapper))
}
