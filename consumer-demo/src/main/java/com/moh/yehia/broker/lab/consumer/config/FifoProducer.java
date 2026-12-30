package com.moh.yehia.broker.lab.consumer.config;

import io.awspring.cloud.sqs.annotation.SqsListener;
import io.awspring.cloud.sqs.listener.SqsHeaders;
import io.awspring.cloud.sqs.operations.SqsTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Component
public class FifoProducer {

    @Value("${aws.sqs.fifo-queue}")
    private String fifoQueue;

    private static final Logger log = LoggerFactory.getLogger(FifoProducer.class);

    private final SqsTemplate sqsTemplate;
    public FifoProducer(SqsTemplate sqsTemplate) {
        this.sqsTemplate = sqsTemplate;
    }

    public void sendBatchMessages() {
        CompletableFuture.allOf(
                CompletableFuture.runAsync(
                        () -> sqsTemplate.sendManyAsync(fifoQueue, generateBatchMessages("order-A"))
                ),
                CompletableFuture.runAsync(
                        () -> sqsTemplate.sendManyAsync(fifoQueue, generateBatchMessages("order-B"))
                )
        ).join();
        log.info("Batch messages sent to FIFO queue: {}", fifoQueue);
    }

    List<Message<String>> generateBatchMessages(String groupID) {
        List<Message<String>> messages = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            messages.add(MessageBuilder
                    .withPayload("Generated message with ID: " + i + ", inside groupID: " + groupID)
                            .setHeader(SqsHeaders.MessageSystemAttributes.SQS_MESSAGE_DEDUPLICATION_ID_HEADER, "dedup-" + groupID + "-" + i * 10)
                            .setHeader(SqsHeaders.MessageSystemAttributes.SQS_MESSAGE_GROUP_ID_HEADER, groupID)
                    .build()
            );
        }
        log.info("Generated batch messages for group ID: {}", groupID);
        return messages;
    }

    @SqsListener("${aws.sqs.fifo-queue}")
    void consumer(Message<String> message) {
        log.info("Received message payload: {}", message.getPayload());
        if (message.getPayload().contains("A2")) {
            throw new IllegalStateException("poison " + message.getPayload());
        }
    }
}
