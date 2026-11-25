package org.morriswa.kanban

import org.morriswa.Application
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import tools.jackson.databind.ObjectMapper

@AutoConfigureMockMvc
@SpringBootTest(classes = [Application::class])
class TestBed {
    @Autowired
    protected lateinit var objectMapper: ObjectMapper
}
