package com.moh.yehia.broker.lab.outbox.pattern;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class OutboxPatternApplicationTests {

    @Test
    void contextLoads() {
    }

}
