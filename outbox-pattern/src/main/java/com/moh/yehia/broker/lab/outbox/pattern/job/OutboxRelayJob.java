package com.moh.yehia.broker.lab.outbox.pattern.job;

import com.moh.yehia.broker.lab.outbox.pattern.dto.Outbox;
import com.moh.yehia.broker.lab.outbox.pattern.repository.OutBoxRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sns.model.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class OutboxRelayJob {
    private static final Logger log = LoggerFactory.getLogger(OutboxRelayJob.class);

    private static final int MAX_RETRIES = 5;
    private static final int BATCH_SIZE = 10;
    private final OutBoxRepository outBoxRepository;
    private final SnsClient snsClient;

    @Value("${sns.topic-arn}")
    private String topicArn;

    public OutboxRelayJob(OutBoxRepository outBoxRepository, SnsClient snsClient) {
        this.outBoxRepository = outBoxRepository;
        this.snsClient = snsClient;
    }

    @Scheduled(fixedRate = 10_000)
    public void relayOutbox() {
        log.info("Relaying outbox messages...");
        List<Outbox> relayOutboxMessages = outBoxRepository.relayOutboxMessages(MAX_RETRIES, BATCH_SIZE);
        log.info("Relayed outbox messages: {}", relayOutboxMessages.size());
        if (relayOutboxMessages.isEmpty()) {
            log.info("No outbox messages to relay.");
            return;
        }
        relayOutboxMessages.forEach(outbox -> log.info("Relaying outbox message: {}", outbox.id()));
        // start sending these messages to the message broker or external system
        var publishBatchRequestEntries = createPublishBatchRequestEntries(relayOutboxMessages);
        PublishBatchResponse publishBatchResponse = snsClient.publishBatch(PublishBatchRequest.builder()
                .publishBatchRequestEntries(publishBatchRequestEntries)
                .topicArn(topicArn)
                .build());

        log.info("Publish batch response: {}", publishBatchResponse);
        if (!publishBatchResponse.failed().isEmpty()) {
            List<String> failedIds = publishBatchResponse.failed().stream()
                    .map(BatchResultErrorEntry::id)
                    .toList();
            if (!failedIds.isEmpty()) {
                outBoxRepository.incrementRetryCount(failedIds);
            }
        }

        if (!publishBatchResponse.successful().isEmpty()) {
            log.info("Successfully published batch response: {}", publishBatchResponse.successful());
            List<String> successfulIds = publishBatchResponse.successful().stream()
                    .map(PublishBatchResultEntry::id)
                    .toList();
            log.info("Successfully published outbox messages with IDs: {}", successfulIds);
            if (!successfulIds.isEmpty()) {
                outBoxRepository.markAsPublished(successfulIds);
            }
        }
    }

    private ArrayList<PublishBatchRequestEntry> createPublishBatchRequestEntries(List<Outbox> relayOutboxMessages) {
        var publishBatchRequestEntries = new ArrayList<PublishBatchRequestEntry>();
        for (Outbox outbox : relayOutboxMessages) {
            PublishBatchRequestEntry entry = PublishBatchRequestEntry.builder()
                    .id(outbox.id())
                    .message(outbox.payload())
                    .messageAttributes(
                            Map.of(
                                    "eventType", MessageAttributeValue.builder()
                                            .dataType("String")
                                            .stringValue(outbox.eventType())
                                            .build(),
                                    "outboxId", MessageAttributeValue.builder()
                                            .dataType("String")
                                            .stringValue(outbox.id())
                                            .build()
                            )
                    )
                    .build();
            publishBatchRequestEntries.add(entry);
        }
        return publishBatchRequestEntries;
    }
}
