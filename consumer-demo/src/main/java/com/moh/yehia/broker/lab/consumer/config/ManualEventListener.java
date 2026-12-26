package com.moh.yehia.broker.lab.consumer.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.sqs.SqsAsyncClient;
import software.amazon.awssdk.services.sqs.model.ReceiveMessageResponse;
import software.amazon.awssdk.services.sqs.model.SendMessageBatchRequestEntry;
import software.amazon.awssdk.services.sqs.model.SendMessageBatchResponse;

import java.util.List;
import java.util.UUID;

@Component
public class ManualEventListener {
    private static final Logger log = LoggerFactory.getLogger(ManualEventListener.class);
    private final SqsAsyncClient sqsAsyncClient;

    public ManualEventListener(SqsAsyncClient sqsAsyncClient) {
        this.sqsAsyncClient = sqsAsyncClient;
    }

    public ReceiveMessageResponse receiveMessages(String queueURL) {

        return sqsAsyncClient.receiveMessage(builder -> builder.queueUrl(queueURL)
                        .maxNumberOfMessages(10) // max number of messages received from one request (between 1 & 10)
                        .waitTimeSeconds(10) // controls the long polling duration for only one receive request
                        .build())
                .join();
    }

    public void sendBatch(String queueURL) {
        var entries = List.of(
                SendMessageBatchRequestEntry.builder()
                        .id(UUID.randomUUID().toString())
                        .messageBody(UUID.randomUUID().toString())
//                        .delaySeconds(10)
                        .build(),
                SendMessageBatchRequestEntry.builder()
                        .id(UUID.randomUUID().toString())
                        .messageBody(UUID.randomUUID().toString())
                        .build(),
                SendMessageBatchRequestEntry.builder()
                        .id(UUID.randomUUID().toString())
                        .messageBody(UUID.randomUUID().toString())
                        .build(),
                SendMessageBatchRequestEntry.builder()
                        .id(UUID.randomUUID().toString())
                        .messageBody(UUID.randomUUID().toString())
                        .build()
        );
        for (int i = 0; i < 2; i++) {
            log.info("Sending batch {}", i);
            SendMessageBatchResponse sendMessageBatchResponse = sqsAsyncClient.sendMessageBatch(builder -> builder.queueUrl(queueURL)
                            .entries(entries)
                            .build())
                    .join();
            log.info("Batch send response: {}", sendMessageBatchResponse);
            sendMessageBatchResponse.failed().forEach(failure -> log.error("Failed to send message: {}", failure));
            sendMessageBatchResponse.successful().forEach(success -> log.info("Successfully sent message: {}", success));
        }
    }
}
