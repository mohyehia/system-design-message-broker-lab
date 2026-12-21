package com.moh.yehia.broker.lab.consumer.config;

import io.awspring.cloud.sqs.annotation.SqsHandler;
import io.awspring.cloud.sqs.annotation.SqsListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
@SqsListener(value = "${aws.sqs.longer-process-queue-name}", acknowledgementMode = "ON_SUCCESS")
public class LongerProcessingConsumer {
    private static final Logger log = LoggerFactory.getLogger(LongerProcessingConsumer.class);
    @SqsHandler
    void handle(String message) throws InterruptedException{
        log.info("Received message: {}", message);
        // Simulate longer processing time
        Thread.sleep(10000);
        log.info("Finished processing message: {}", message);
    }
}
