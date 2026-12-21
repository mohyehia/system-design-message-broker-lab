package com.moh.yehia.broker.lab.consumer.config;

import io.awspring.cloud.sqs.annotation.SqsHandler;
import io.awspring.cloud.sqs.annotation.SqsListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
@SqsListener(value = "${aws.sqs.failed-process-queue-name}", acknowledgementMode = "ON_SUCCESS")
public class FailedProcessingConsumer {
    private static final Logger log = LoggerFactory.getLogger(FailedProcessingConsumer.class);

    @SqsHandler
    void handle(String message) {
        log.info("Received message: {}", message);
        // Simulate processing that fails
        throw new IllegalStateException("Simulated processing failure for message: " + message);
    }
}
