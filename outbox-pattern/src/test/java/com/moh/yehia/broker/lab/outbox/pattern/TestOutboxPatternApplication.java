package com.moh.yehia.broker.lab.outbox.pattern;

import org.springframework.boot.SpringApplication;

public class TestOutboxPatternApplication {

    public static void main(String[] args) {
        SpringApplication.from(OutboxPatternApplication::main).with(TestcontainersConfiguration.class).run(args);
    }

}
