package org.morriswa.kanban

import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.test.util.AssertionErrors.fail
import tools.jackson.databind.ObjectMapper
import java.time.Duration

@AutoConfigureMockMvc
@SpringBootTest(classes = [Application::class])
class TestBed {
    private val log = LoggerFactory.getLogger(javaClass)

    @Autowired
    protected lateinit var objectMapper: ObjectMapper

    fun <T> retry(
        item: () -> T,
        untilTrue: (T) -> Boolean,
        max: Int,
        interval: Duration,
    ): T? {
        for (i in 1..max) {
            val tried = item()
            if (untilTrue(tried)) {
                return tried
            } else {
                Thread.sleep(interval.toMillis())
            }
        }
        return null
    }

    fun <T> wait(
        item: () -> T,
        untilTrue: (T) -> Boolean,
        max: Int,
        interval: Duration,
    ) {
        for (i in 1..max) {
            log.debug("wait call try {}", i)
            val tried = item()
            if (untilTrue(tried)) {
                return
            } else {
                Thread.sleep(interval.toMillis())
            }
        }
        fail("bye")
    }
}
