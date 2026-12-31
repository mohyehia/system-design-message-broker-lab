package com.moh.yehia.broker.lab.outbox.pattern.repository;

import com.moh.yehia.broker.lab.outbox.pattern.dto.Outbox;
import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.ListCrudRepository;

import java.time.Instant;
import java.util.List;

public interface OutBoxRepository extends ListCrudRepository<Outbox, String> {
    @Query("SELECT * FROM outbox ob where ob.published_at is null and ob.retry_count < :maxRetries limit :batchSize for update skip locked")
    List<Outbox> relayOutboxMessages(int maxRetries, int batchSize);

    @Modifying
    @Query("UPDATE outbox SET published_at = now() WHERE id IN (:outboxIds)")
    void markAsPublished(List<String> outboxIds);

    @Modifying
    @Query("UPDATE outbox SET retry_count = retry_count + 1 WHERE id IN (:outboxIds)")
    void incrementRetryCount(List<String> outboxIds);

    @Modifying
    @Query("DELETE FROM outbox WHERE id in (select id from outbox where published_at < :cutOff limit :batchSize)")
    int deletePublishedOlderThan(Instant cutOff, int batchSize);
}
