package org.morriswa.kanban;

import org.junit.jupiter.api.Test;
import org.morriswa.kanban.spring.Application
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(classes = [Application::class])
class ApplicationTests {
    @Test
    fun contextLoads() {
    }
}
