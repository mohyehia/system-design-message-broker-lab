package com.moh.yehia.broker.lab.consumer.config;

import io.awspring.cloud.sqs.annotation.SqsListener;
import io.awspring.cloud.sqs.listener.acknowledgement.Acknowledgement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class ManualAcknowledgementConsumer {
    private static final Logger log = LoggerFactory.getLogger(ManualAcknowledgementConsumer.class);
    @SqsListener(value = "${aws.sqs.manual-ack-queue-name}", acknowledgementMode = "MANUAL")
    void handleWithManualAcknowledgement(String message, Acknowledgement acknowledgement) throws InterruptedException{
        log.info("Received message: {}", message);
        // Simulate processing logic
        // Simulate processing time
        Thread.sleep(2000);
        // Acknowledge the message after successful processing
        acknowledgement.acknowledge();
        log.info("Acknowledged message: {}", message);
    }
}
