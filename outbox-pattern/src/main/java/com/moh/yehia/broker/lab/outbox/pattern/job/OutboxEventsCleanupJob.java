package com.moh.yehia.broker.lab.outbox.pattern.job;

import com.moh.yehia.broker.lab.outbox.pattern.repository.OutBoxRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;

@Component
public class OutboxEventsCleanupJob {
    private static final Logger log = LoggerFactory.getLogger(OutboxEventsCleanupJob.class);
    private final OutBoxRepository outBoxRepository;
    private static final int BATCH_SIZE = 1000;

    public OutboxEventsCleanupJob(OutBoxRepository outBoxRepository) {
        this.outBoxRepository = outBoxRepository;
    }

    @Scheduled(cron = "0 0 0 * * *")
    public void cleanupOutboxEvents() {
        log.info("Running OutboxEventsCleanupJob.cleanupOutboxEvents...");
        // Add cleanup logic here
        Instant cutOff = Instant.now().minus(Duration.ofDays(3));
        int deleted;
        do {
            deleted = outBoxRepository.deletePublishedOlderThan(cutOff, BATCH_SIZE);
            log.info("Deleted {} outbox events older than {}", deleted, cutOff);
        } while (deleted == BATCH_SIZE);
    }
}
